"""Tests for data models."""
import pytest
from datetime import datetime
from pydantic import ValidationError
from app.models import (
    ChangeAnalysisRequest,
    AnalysisReport,
    ImpactScore,
    AffectedService,
    Stakeholder,
    Recommendation,
    FileChange,
    DependencyInfo,
)


def test_file_change_model():
    """Test FileChange model."""
    file_change = FileChange(
        path="test.py",
        additions=10,
        deletions=5,
        changes=15
    )
    assert file_change.path == "test.py"
    assert file_change.additions == 10
    assert file_change.deletions == 5
    assert file_change.changes == 15


def test_dependency_info_model():
    """Test DependencyInfo model."""
    dep = DependencyInfo(
        name="fastapi",
        version="0.104.1",
        ecosystem="pip"
    )
    assert dep.name == "fastapi"
    assert dep.version == "0.104.1"
    assert dep.ecosystem == "pip"


def test_change_analysis_request_model():
    """Test ChangeAnalysisRequest model."""
    request = ChangeAnalysisRequest(
        repository="test/repo",
        pull_request_number=123,
        branch="feature/test",
        files_changed=[
            FileChange(path="test.py", additions=10, deletions=5, changes=15)
        ]
    )
    assert request.repository == "test/repo"
    assert request.pull_request_number == 123
    assert request.branch == "feature/test"
    assert request.base_branch == "main"  # Default value
    assert len(request.files_changed) == 1


def test_change_analysis_request_validation():
    """Test ChangeAnalysisRequest validation."""
    with pytest.raises(ValidationError):
        ChangeAnalysisRequest(
            # Missing required fields
            repository="test/repo"
        )


def test_impact_score_model():
    """Test ImpactScore model."""
    score = ImpactScore(
        level="high",
        score=0.8,
        confidence=0.9,
        rationale="Critical changes"
    )
    assert score.level == "high"
    assert score.score == 0.8
    assert score.confidence == 0.9


def test_impact_score_validation():
    """Test ImpactScore validation."""
    with pytest.raises(ValidationError):
        ImpactScore(
            level="invalid",  # Invalid level
            score=0.8,
            confidence=0.9,
            rationale="Test"
        )


def test_affected_service_model():
    """Test AffectedService model."""
    service = AffectedService(
        name="api-service",
        impact_level="high",
        confidence=0.9,
        reason="Direct changes",
        affected_components=["routes", "models"]
    )
    assert service.name == "api-service"
    assert service.impact_level == "high"
    assert len(service.affected_components) == 2


def test_stakeholder_model():
    """Test Stakeholder model."""
    stakeholder = Stakeholder(
        name="Backend Team",
        role="Owners",
        reason="Code changes",
        priority="high"
    )
    assert stakeholder.name == "Backend Team"
    assert stakeholder.role == "Owners"
    assert stakeholder.priority == "high"


def test_recommendation_model():
    """Test Recommendation model."""
    rec = Recommendation(
        category="testing",
        priority="high",
        action="Run integration tests",
        rationale="Ensure compatibility"
    )
    assert rec.category == "testing"
    assert rec.priority == "high"
    assert rec.action == "Run integration tests"


def test_analysis_report_model():
    """Test AnalysisReport model."""
    report = AnalysisReport(
        analysis_id="test-123",
        timestamp=datetime.utcnow(),
        repository="test/repo",
        pull_request_number=123,
        summary="Test summary",
        context="Test context",
        overall_impact=ImpactScore(
            level="medium",
            score=0.6,
            confidence=0.8,
            rationale="Test"
        ),
        affected_services=[],
        stakeholders=[],
        recommendations=[],
        confidence_score=0.8,
        processing_time_ms=1000,
        llm_provider="test",
        model_used="test-model"
    )
    assert report.analysis_id == "test-123"
    assert report.repository == "test/repo"
    assert report.pull_request_number == 123
    assert report.confidence_score == 0.8
    assert report.processing_time_ms == 1000
