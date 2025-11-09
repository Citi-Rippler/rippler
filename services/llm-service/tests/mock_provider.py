"""Mock LLM provider for testing."""
from app.services.base_provider import BaseLLMProvider


class MockLLMProvider(BaseLLMProvider):
    """Mock LLM provider for testing."""
    
    def __init__(self):
        """Initialize mock provider."""
        self._mock_response = None
    
    def set_mock_response(self, response: str):
        """Set the mock response to return."""
        self._mock_response = response
    
    async def generate(self, prompt: str, **kwargs) -> str:
        """Generate mock text."""
        if self._mock_response:
            return self._mock_response
        
        # Default mock response
        return """{
            "summary": "Mock analysis of code changes",
            "context": "This is a mock analysis for testing purposes",
            "overall_impact": {
                "level": "medium",
                "score": 0.6,
                "confidence": 0.8,
                "rationale": "Mock impact assessment"
            },
            "affected_services": [
                {
                    "name": "test-service",
                    "impact_level": "medium",
                    "confidence": 0.8,
                    "reason": "Mock reason",
                    "affected_components": ["test-component"]
                }
            ],
            "stakeholders": [
                {
                    "name": "Test Team",
                    "role": "Owners",
                    "reason": "Mock reason",
                    "priority": "high"
                }
            ],
            "recommendations": [
                {
                    "category": "testing",
                    "priority": "high",
                    "action": "Run tests",
                    "rationale": "Mock rationale"
                }
            ]
        }"""
    
    async def health_check(self) -> bool:
        """Mock health check."""
        return True
    
    @property
    def provider_name(self) -> str:
        """Get provider name."""
        return "mock"
    
    @property
    def model_name(self) -> str:
        """Get model name."""
        return "mock-model"
