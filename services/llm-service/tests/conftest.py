"""Test configuration."""
import pytest
import os

# Set test environment variables
os.environ["OPENAI_API_KEY"] = "test-key"
os.environ["ANTHROPIC_API_KEY"] = "test-key"
os.environ["LLM_PROVIDER"] = "openai"  # Use openai for tests (will be mocked)
os.environ["REDIS_URL"] = "redis://localhost:6379"


@pytest.fixture
def sample_analysis_request():
    """Sample analysis request for testing."""
    from app.models import ChangeAnalysisRequest, FileChange, DependencyInfo
    
    return ChangeAnalysisRequest(
        repository="test/repo",
        pull_request_number=123,
        branch="feature/test",
        base_branch="main",
        files_changed=[
            FileChange(
                path="src/main.py",
                additions=10,
                deletions=5,
                changes=15,
                patch="@@ -1,5 +1,10 @@\n+def new_function():\n+    pass"
            ),
            FileChange(
                path="tests/test_main.py",
                additions=20,
                deletions=0,
                changes=20
            )
        ],
        dependencies=[
            DependencyInfo(
                name="fastapi",
                version="0.104.1",
                ecosystem="pip"
            )
        ],
        commit_messages=[
            "feat: add new feature",
            "test: add tests"
        ],
        description="Add new feature with tests",
        affected_services=["api-service", "worker-service"],
        test_mode=True
    )


@pytest.fixture
def mock_llm_response():
    """Mock LLM response for testing."""
    return """{
        "summary": "Added new feature with comprehensive tests",
        "context": "This PR introduces a new feature in the main service with corresponding test coverage",
        "overall_impact": {
            "level": "medium",
            "score": 0.6,
            "confidence": 0.8,
            "rationale": "Moderate changes with good test coverage"
        },
        "affected_services": [
            {
                "name": "api-service",
                "impact_level": "medium",
                "confidence": 0.8,
                "reason": "Direct changes to API endpoints",
                "affected_components": ["main", "routes"]
            },
            {
                "name": "worker-service",
                "impact_level": "low",
                "confidence": 0.6,
                "reason": "Shared dependency update",
                "affected_components": ["tasks"]
            }
        ],
        "stakeholders": [
            {
                "name": "Backend Team",
                "role": "Owners",
                "reason": "Changes to core API",
                "priority": "high"
            },
            {
                "name": "QA Team",
                "role": "Testing",
                "reason": "New feature requires testing",
                "priority": "medium"
            }
        ],
        "recommendations": [
            {
                "category": "testing",
                "priority": "high",
                "action": "Run integration tests before deployment",
                "rationale": "Ensure new feature works with existing system"
            },
            {
                "category": "monitoring",
                "priority": "medium",
                "action": "Monitor API response times",
                "rationale": "New feature may impact performance"
            }
        ]
    }"""
