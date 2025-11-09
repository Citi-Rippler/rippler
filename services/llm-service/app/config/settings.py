"""Configuration settings for the LLM service."""
import os
from typing import Literal
from pydantic import ConfigDict
from pydantic_settings import BaseSettings


class Settings(BaseSettings):
    """Application settings."""
    
    model_config = ConfigDict(
        env_file=".env",
        case_sensitive=False
    )
    
    # Service configuration
    service_name: str = "llm-service"
    service_version: str = "1.0.0"
    
    # API configuration
    api_host: str = "0.0.0.0"
    api_port: int = 8002
    
    # LLM Provider configuration
    llm_provider: Literal["openai", "anthropic", "local"] = "openai"
    
    # OpenAI configuration
    openai_api_key: str = os.getenv("OPENAI_API_KEY", "")
    openai_model: str = "gpt-4o-mini"
    openai_max_tokens: int = 2000
    openai_temperature: float = 0.3
    
    # Anthropic configuration
    anthropic_api_key: str = os.getenv("ANTHROPIC_API_KEY", "")
    anthropic_model: str = "claude-3-haiku-20240307"
    anthropic_max_tokens: int = 2000
    anthropic_temperature: float = 0.3
    
    # Local model configuration
    local_model_name: str = "microsoft/phi-2"
    local_model_max_length: int = 2000
    local_model_device: str = "cpu"  # or "cuda" if GPU available
    
    # Redis configuration
    redis_url: str = os.getenv("REDIS_URL", "redis://localhost:6379")
    cache_ttl: int = 3600  # 1 hour
    
    # Performance settings
    max_retries: int = 3
    retry_delay: float = 1.0
    timeout: int = 30
    
    # Rate limiting
    rate_limit_requests: int = 10
    rate_limit_window: int = 60  # seconds


settings = Settings()
