"""Impact analysis service."""
import logging
import json
import time
import uuid
from datetime import datetime
from typing import Optional
import redis.asyncio as redis
from ..models import (
    ChangeAnalysisRequest,
    AnalysisReport,
    ImpactScore,
    AffectedService,
    Stakeholder,
    Recommendation,
)
from ..config import settings
from ..utils import (
    IMPACT_ANALYSIS_PROMPT,
    SIMPLIFIED_ANALYSIS_PROMPT,
    extract_json_from_response,
    format_files_summary,
    format_dependencies_summary,
    format_commit_messages,
    format_affected_services,
)
from .base_provider import BaseLLMProvider
from .openai_provider import OpenAIProvider
from .anthropic_provider import AnthropicProvider
from .local_provider import LocalModelProvider

logger = logging.getLogger(__name__)


class AnalysisService:
    """Service for performing impact analysis using LLMs."""
    
    def __init__(self):
        """Initialize analysis service."""
        self.redis_client: Optional[redis.Redis] = None
        self.llm_provider: Optional[BaseLLMProvider] = None
        self._initialize_provider()
    
    def _initialize_provider(self):
        """Initialize the LLM provider based on configuration."""
        provider_type = settings.llm_provider.lower()
        
        try:
            if provider_type == "openai":
                if settings.openai_api_key:
                    self.llm_provider = OpenAIProvider()
                    logger.info("Initialized OpenAI provider")
                else:
                    logger.warning("OpenAI API key not found, trying local model")
                    try:
                        self.llm_provider = LocalModelProvider()
                    except ImportError as e:
                        logger.error(f"Local model not available: {e}")
                        raise ValueError(
                            "No LLM provider available. Please set OPENAI_API_KEY or ANTHROPIC_API_KEY, "
                            "or install local model dependencies with: pip install -r requirements-local.txt"
                        )
            elif provider_type == "anthropic":
                if settings.anthropic_api_key:
                    self.llm_provider = AnthropicProvider()
                    logger.info("Initialized Anthropic provider")
                else:
                    logger.warning("Anthropic API key not found, trying local model")
                    try:
                        self.llm_provider = LocalModelProvider()
                    except ImportError as e:
                        logger.error(f"Local model not available: {e}")
                        raise ValueError(
                            "No LLM provider available. Please set OPENAI_API_KEY or ANTHROPIC_API_KEY, "
                            "or install local model dependencies with: pip install -r requirements-local.txt"
                        )
            else:  # local
                try:
                    self.llm_provider = LocalModelProvider()
                    logger.info("Initialized local model provider")
                except ImportError as e:
                    logger.error(f"Local model not available: {e}")
                    raise ValueError(
                        "Local model dependencies not installed. "
                        "Install with: pip install -r requirements-local.txt "
                        "or set OPENAI_API_KEY or ANTHROPIC_API_KEY to use API providers"
                    )
        except ValueError:
            raise
        except Exception as e:
            logger.error(f"Failed to initialize primary provider: {e}")
            logger.info("Trying fallback options...")
            
            # Try fallback options
            if settings.openai_api_key:
                try:
                    self.llm_provider = OpenAIProvider()
                    logger.info("Initialized OpenAI as fallback")
                    return
                except Exception:
                    pass
            
            if settings.anthropic_api_key:
                try:
                    self.llm_provider = AnthropicProvider()
                    logger.info("Initialized Anthropic as fallback")
                    return
                except Exception:
                    pass
            
            raise ValueError(
                "No LLM provider available. Please set OPENAI_API_KEY or ANTHROPIC_API_KEY, "
                "or install local model dependencies with: pip install -r requirements-local.txt"
            )
    
    async def initialize_redis(self):
        """Initialize Redis connection."""
        try:
            self.redis_client = await redis.from_url(
                settings.redis_url,
                encoding="utf-8",
                decode_responses=True
            )
            logger.info("Redis connection established")
        except Exception as e:
            logger.error(f"Failed to connect to Redis: {e}")
            self.redis_client = None
    
    async def close_redis(self):
        """Close Redis connection."""
        if self.redis_client:
            await self.redis_client.close()
    
    async def _get_cached_analysis(self, cache_key: str) -> Optional[dict]:
        """Get cached analysis result."""
        if not self.redis_client:
            return None
        
        try:
            cached = await self.redis_client.get(cache_key)
            if cached:
                logger.info(f"Cache hit for key: {cache_key}")
                return json.loads(cached)
        except Exception as e:
            logger.error(f"Cache retrieval error: {e}")
        
        return None
    
    async def _cache_analysis(self, cache_key: str, result: dict):
        """Cache analysis result."""
        if not self.redis_client:
            return
        
        try:
            await self.redis_client.setex(
                cache_key,
                settings.cache_ttl,
                json.dumps(result)
            )
            logger.info(f"Cached result with key: {cache_key}")
        except Exception as e:
            logger.error(f"Cache storage error: {e}")
    
    def _generate_cache_key(self, request: ChangeAnalysisRequest) -> str:
        """Generate cache key for a request."""
        # Create a deterministic key based on request content
        key_parts = [
            request.repository,
            str(request.pull_request_number),
            request.branch,
            str(len(request.files_changed)),
        ]
        return f"analysis:{':'.join(key_parts)}"
    
    def _build_prompt(self, request: ChangeAnalysisRequest) -> str:
        """Build prompt for LLM."""
        files_summary = format_files_summary(request.files_changed)
        dependencies_summary = format_dependencies_summary(request.dependencies or [])
        commit_messages = format_commit_messages(request.commit_messages or [])
        affected_services = format_affected_services(request.affected_services or [])
        
        # Use simplified prompt for local models or if many files changed
        use_simplified = (
            self.llm_provider.provider_name == "local" or 
            len(request.files_changed) > 50
        )
        
        template = SIMPLIFIED_ANALYSIS_PROMPT if use_simplified else IMPACT_ANALYSIS_PROMPT
        
        return template.format(
            repository=request.repository,
            pull_request_number=request.pull_request_number,
            branch=request.branch,
            base_branch=request.base_branch,
            description=request.description or "No description provided",
            num_files=len(request.files_changed),
            files_summary=files_summary,
            dependencies_summary=dependencies_summary,
            commit_messages=commit_messages,
            affected_services=affected_services,
        )
    
    def _parse_llm_response(self, response_text: str, request: ChangeAnalysisRequest) -> dict:
        """Parse LLM response into structured format."""
        try:
            # Extract JSON from response
            data = extract_json_from_response(response_text)
            
            # Ensure all required fields exist with defaults
            return {
                "summary": data.get("summary", "Analysis completed"),
                "context": data.get("context", "Impact analysis performed on code changes"),
                "overall_impact": data.get("overall_impact", {
                    "level": "medium",
                    "score": 0.5,
                    "confidence": 0.7,
                    "rationale": "Automated analysis"
                }),
                "affected_services": data.get("affected_services", []),
                "stakeholders": data.get("stakeholders", []),
                "recommendations": data.get("recommendations", []),
            }
        except Exception as e:
            logger.error(f"Failed to parse LLM response: {e}")
            # Return minimal valid response
            return {
                "summary": "Analysis completed with limited information",
                "context": "Unable to fully parse LLM response",
                "overall_impact": {
                    "level": "medium",
                    "score": 0.5,
                    "confidence": 0.5,
                    "rationale": "Parse error occurred"
                },
                "affected_services": [],
                "stakeholders": [],
                "recommendations": [],
            }
    
    async def analyze(self, request: ChangeAnalysisRequest) -> AnalysisReport:
        """
        Perform impact analysis on code changes.
        
        Args:
            request: Analysis request with change information
            
        Returns:
            Complete analysis report
        """
        start_time = time.time()
        analysis_id = str(uuid.uuid4())
        
        # Check cache (unless in test mode)
        if not request.test_mode:
            cache_key = self._generate_cache_key(request)
            cached_result = await self._get_cached_analysis(cache_key)
            if cached_result:
                # Return cached result with new metadata
                cached_result["analysis_id"] = analysis_id
                cached_result["timestamp"] = datetime.utcnow()
                return AnalysisReport(**cached_result)
        
        # Build prompt
        prompt = self._build_prompt(request)
        
        # Generate analysis using LLM
        logger.info(f"Generating analysis with {self.llm_provider.provider_name}")
        response_text = await self.llm_provider.generate(prompt)
        
        # Parse response
        parsed_data = self._parse_llm_response(response_text, request)
        
        # Calculate processing time
        processing_time_ms = int((time.time() - start_time) * 1000)
        
        # Build complete report
        report_data = {
            "analysis_id": analysis_id,
            "timestamp": datetime.utcnow(),
            "repository": request.repository,
            "pull_request_number": request.pull_request_number,
            "summary": parsed_data["summary"],
            "context": parsed_data["context"],
            "overall_impact": ImpactScore(**parsed_data["overall_impact"]),
            "affected_services": [
                AffectedService(**service) 
                for service in parsed_data["affected_services"]
            ],
            "stakeholders": [
                Stakeholder(**stakeholder) 
                for stakeholder in parsed_data["stakeholders"]
            ],
            "recommendations": [
                Recommendation(**rec) 
                for rec in parsed_data["recommendations"]
            ],
            "confidence_score": parsed_data["overall_impact"].get("confidence", 0.7),
            "processing_time_ms": processing_time_ms,
            "llm_provider": self.llm_provider.provider_name,
            "model_used": self.llm_provider.model_name,
        }
        
        report = AnalysisReport(**report_data)
        
        # Cache result (unless in test mode)
        if not request.test_mode:
            await self._cache_analysis(
                cache_key,
                report.model_dump(mode='json')
            )
        
        logger.info(f"Analysis completed in {processing_time_ms}ms")
        
        return report
    
    async def health_check(self) -> dict:
        """Check health of the analysis service."""
        llm_healthy = False
        redis_healthy = False
        
        # Check LLM provider
        try:
            llm_healthy = await self.llm_provider.health_check()
        except Exception as e:
            logger.error(f"LLM health check failed: {e}")
        
        # Check Redis
        try:
            if self.redis_client:
                await self.redis_client.ping()
                redis_healthy = True
        except Exception as e:
            logger.error(f"Redis health check failed: {e}")
        
        return {
            "service": "llm-service",
            "status": "healthy" if llm_healthy else "degraded",
            "llm_provider": self.llm_provider.provider_name,
            "model": self.llm_provider.model_name,
            "llm_healthy": llm_healthy,
            "redis_healthy": redis_healthy,
        }
