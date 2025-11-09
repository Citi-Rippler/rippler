"""Local model provider using Hugging Face Transformers."""
import logging
from typing import Optional

logger = logging.getLogger(__name__)

try:
    import torch
    from transformers import AutoTokenizer, AutoModelForCausalLM, pipeline
    TRANSFORMERS_AVAILABLE = True
except ImportError:
    TRANSFORMERS_AVAILABLE = False
    logger.warning("Transformers not installed. Install with: pip install -r requirements-local.txt")

from tenacity import retry, stop_after_attempt, wait_exponential
from .base_provider import BaseLLMProvider
from ..config import settings


class LocalModelProvider(BaseLLMProvider):
    """Local model provider using Hugging Face transformers."""
    
    def __init__(self, model_name: Optional[str] = None):
        """Initialize local model provider."""
        if not TRANSFORMERS_AVAILABLE:
            raise ImportError(
                "Transformers library not available. "
                "Install with: pip install -r requirements-local.txt"
            )
        
        self.model_name_str = model_name or settings.local_model_name
        self.device = settings.local_model_device
        self.max_length = settings.local_model_max_length
        
        logger.info(f"Loading local model: {self.model_name_str}")
        
        # Initialize tokenizer and model
        try:
            self.tokenizer = AutoTokenizer.from_pretrained(
                self.model_name_str,
                trust_remote_code=True
            )
            
            self.model = AutoModelForCausalLM.from_pretrained(
                self.model_name_str,
                trust_remote_code=True,
                torch_dtype=torch.float16 if self.device == "cuda" else torch.float32,
                device_map="auto" if self.device == "cuda" else None
            )
            
            if self.device == "cpu":
                self.model = self.model.to(self.device)
            
            self.model.eval()
            
            # Create pipeline
            self.pipe = pipeline(
                "text-generation",
                model=self.model,
                tokenizer=self.tokenizer,
                device=0 if self.device == "cuda" else -1
            )
            
            logger.info(f"Local model loaded successfully on {self.device}")
        except Exception as e:
            logger.error(f"Failed to load local model: {e}")
            raise
    
    @retry(
        stop=stop_after_attempt(settings.max_retries),
        wait=wait_exponential(multiplier=settings.retry_delay, min=1, max=10)
    )
    async def generate(self, prompt: str, **kwargs) -> str:
        """
        Generate text using local model.
        
        Args:
            prompt: Input prompt
            **kwargs: Additional parameters
            
        Returns:
            Generated text
        """
        try:
            # Add instruction formatting for better results
            formatted_prompt = f"""You are an expert software engineer analyzing code changes.

{prompt}

Response (provide only valid JSON):"""
            
            max_length = kwargs.get("max_length", self.max_length)
            temperature = kwargs.get("temperature", 0.3)
            
            # Generate
            outputs = self.pipe(
                formatted_prompt,
                max_length=max_length,
                temperature=temperature,
                do_sample=True,
                top_p=0.95,
                num_return_sequences=1,
                pad_token_id=self.tokenizer.eos_token_id
            )
            
            generated_text = outputs[0]["generated_text"]
            
            # Extract only the response part (after the prompt)
            response = generated_text[len(formatted_prompt):].strip()
            
            return response
        except Exception as e:
            logger.error(f"Local model generation error: {e}")
            raise
    
    async def health_check(self) -> bool:
        """Check if local model is loaded and accessible."""
        try:
            test_prompt = "Test"
            test_output = self.pipe(
                test_prompt,
                max_length=50,
                num_return_sequences=1
            )
            return len(test_output) > 0
        except Exception as e:
            logger.error(f"Local model health check failed: {e}")
            return False
    
    @property
    def provider_name(self) -> str:
        """Get provider name."""
        return "local"
    
    @property
    def model_name(self) -> str:
        """Get model name."""
        return self.model_name_str
