"""Tests for API endpoints."""
import pytest
from httpx import AsyncClient, ASGITransport
from unittest.mock import patch
from app.main import app
from tests.mock_provider import MockLLMProvider


@pytest.fixture
def mock_llm_provider():
    """Create a mock LLM provider."""
    return MockLLMProvider()


@pytest.mark.asyncio
async def test_root_endpoint():
    """Test root endpoint."""
    transport = ASGITransport(app=app)
    async with AsyncClient(transport=transport, base_url="http://test") as client:
        response = await client.get("/")
        assert response.status_code == 200
        data = response.json()
        assert "service" in data
        assert "version" in data
        assert "status" in data
        assert data["status"] == "running"


@pytest.mark.asyncio
async def test_health_endpoint():
    """Test health check endpoint."""
    with patch('app.api.routes.analysis_service.llm_provider') as mock_provider:
        mock_provider.provider_name = "mock"
        mock_provider.model_name = "mock-model"
        mock_provider.health_check.return_value = True
        
        transport = ASGITransport(app=app)
        async with AsyncClient(transport=transport, base_url="http://test") as client:
            response = await client.get("/health")
            assert response.status_code == 200
            data = response.json()
            assert "status" in data
            assert "service" in data
            assert "version" in data
            assert "timestamp" in data


@pytest.mark.asyncio
async def test_api_health_endpoint():
    """Test API health check endpoint."""
    with patch('app.api.routes.analysis_service.llm_provider') as mock_provider:
        mock_provider.provider_name = "mock"
        mock_provider.model_name = "mock-model"
        mock_provider.health_check.return_value = True
        
        transport = ASGITransport(app=app)
        async with AsyncClient(transport=transport, base_url="http://test") as client:
            response = await client.get("/api/v1/health")
            assert response.status_code == 200
            data = response.json()
            assert "status" in data
            assert "service" in data


@pytest.mark.asyncio
async def test_analyze_endpoint_validation(sample_analysis_request, mock_llm_provider):
    """Test analyze endpoint with valid request."""
    with patch('app.api.routes.analysis_service.llm_provider', mock_llm_provider):
        transport = ASGITransport(app=app)
        async with AsyncClient(transport=transport, base_url="http://test") as client:
            response = await client.post(
                "/api/v1/analyze",
                json=sample_analysis_request.model_dump(mode='json')
            )
            assert response.status_code == 200
            data = response.json()
            
            # Check required fields
            assert "analysis_id" in data
            assert "timestamp" in data
            assert "repository" in data
            assert "pull_request_number" in data
            assert "summary" in data
            assert "context" in data
            assert "overall_impact" in data
            assert "affected_services" in data
            assert "stakeholders" in data
            assert "recommendations" in data
            assert "confidence_score" in data
            assert "processing_time_ms" in data
            assert "llm_provider" in data
            assert "model_used" in data
            
            # Validate structure
            assert isinstance(data["affected_services"], list)
            assert isinstance(data["stakeholders"], list)
            assert isinstance(data["recommendations"], list)


@pytest.mark.asyncio
async def test_analyze_endpoint_invalid_request():
    """Test analyze endpoint with invalid request."""
    transport = ASGITransport(app=app)
    async with AsyncClient(transport=transport, base_url="http://test") as client:
        response = await client.post(
            "/api/v1/analyze",
            json={}  # Missing required fields
        )
        assert response.status_code == 422  # Validation error
