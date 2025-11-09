"""Tests for utility functions."""
import pytest
from app.utils import (
    extract_json_from_response,
    format_files_summary,
    format_dependencies_summary,
    format_commit_messages,
    format_affected_services,
)
from app.models import FileChange, DependencyInfo


def test_extract_json_from_markdown():
    """Test extracting JSON from markdown code blocks."""
    response = """```json
{
    "summary": "Test summary",
    "impact": "high"
}
```"""
    result = extract_json_from_response(response)
    assert result["summary"] == "Test summary"
    assert result["impact"] == "high"


def test_extract_json_raw():
    """Test extracting raw JSON."""
    response = '{"summary": "Test summary", "impact": "high"}'
    result = extract_json_from_response(response)
    assert result["summary"] == "Test summary"
    assert result["impact"] == "high"


def test_extract_json_with_text():
    """Test extracting JSON from text with JSON embedded."""
    response = """Here is the analysis:
{
    "summary": "Test summary",
    "impact": "high"
}
End of analysis."""
    result = extract_json_from_response(response)
    assert result["summary"] == "Test summary"
    assert result["impact"] == "high"


def test_format_files_summary():
    """Test formatting files summary."""
    files = [
        FileChange(path="file1.py", additions=10, deletions=5, changes=15),
        FileChange(path="file2.py", additions=20, deletions=10, changes=30),
    ]
    result = format_files_summary(files)
    assert "file1.py" in result
    assert "file2.py" in result
    assert "+10/-5" in result
    assert "+20/-10" in result


def test_format_files_summary_many():
    """Test formatting many files (truncation)."""
    files = [
        FileChange(path=f"file{i}.py", additions=1, deletions=1, changes=2)
        for i in range(25)
    ]
    result = format_files_summary(files)
    assert "... and 5 more files" in result


def test_format_dependencies_summary():
    """Test formatting dependencies summary."""
    deps = [
        DependencyInfo(name="fastapi", version="0.104.1", ecosystem="pip"),
        DependencyInfo(name="redis", version="5.0.1", ecosystem="pip"),
    ]
    result = format_dependencies_summary(deps)
    assert "fastapi (0.104.1)" in result
    assert "redis (5.0.1)" in result
    assert "[pip]" in result


def test_format_dependencies_summary_empty():
    """Test formatting empty dependencies."""
    result = format_dependencies_summary([])
    assert result == "No dependency changes"


def test_format_commit_messages():
    """Test formatting commit messages."""
    messages = [
        "feat: add new feature",
        "fix: bug fix",
        "test: add tests"
    ]
    result = format_commit_messages(messages)
    assert "feat: add new feature" in result
    assert "fix: bug fix" in result
    assert "test: add tests" in result


def test_format_commit_messages_empty():
    """Test formatting empty commit messages."""
    result = format_commit_messages([])
    assert result == "No commit messages"


def test_format_affected_services():
    """Test formatting affected services."""
    services = ["api-service", "worker-service", "notification-service"]
    result = format_affected_services(services)
    assert result == "api-service, worker-service, notification-service"


def test_format_affected_services_empty():
    """Test formatting empty affected services."""
    result = format_affected_services([])
    assert result == "Not specified"
