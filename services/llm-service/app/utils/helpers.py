"""Utility functions."""
import json
import re
from typing import Dict, Any


def extract_json_from_response(response_text: str) -> Dict[str, Any]:
    """
    Extract JSON from LLM response, handling markdown code blocks and other formats.
    
    Args:
        response_text: Raw response from LLM
        
    Returns:
        Parsed JSON dictionary
    """
    # Try to find JSON in markdown code blocks
    json_pattern = r"```(?:json)?\s*(\{.*?\})\s*```"
    match = re.search(json_pattern, response_text, re.DOTALL)
    
    if match:
        json_str = match.group(1)
    else:
        # Try to find raw JSON
        json_pattern = r"\{.*\}"
        match = re.search(json_pattern, response_text, re.DOTALL)
        if match:
            json_str = match.group(0)
        else:
            json_str = response_text
    
    # Parse JSON
    try:
        return json.loads(json_str)
    except json.JSONDecodeError as e:
        # If parsing fails, try to clean up the string
        json_str = json_str.strip()
        return json.loads(json_str)


def format_files_summary(files_changed) -> str:
    """Format file changes for prompt."""
    if not files_changed:
        return "No files changed"
    
    summary_lines = []
    for file_change in files_changed[:20]:  # Limit to first 20 files
        summary_lines.append(
            f"- {file_change.path} (+{file_change.additions}/-{file_change.deletions})"
        )
    
    if len(files_changed) > 20:
        summary_lines.append(f"... and {len(files_changed) - 20} more files")
    
    return "\n".join(summary_lines)


def format_dependencies_summary(dependencies) -> str:
    """Format dependency changes for prompt."""
    if not dependencies:
        return "No dependency changes"
    
    summary_lines = []
    for dep in dependencies[:10]:  # Limit to first 10
        version_str = f" ({dep.version})" if dep.version else ""
        summary_lines.append(f"- {dep.name}{version_str} [{dep.ecosystem}]")
    
    if len(dependencies) > 10:
        summary_lines.append(f"... and {len(dependencies) - 10} more dependencies")
    
    return "\n".join(summary_lines)


def format_commit_messages(messages) -> str:
    """Format commit messages for prompt."""
    if not messages:
        return "No commit messages"
    
    return "\n".join([f"- {msg}" for msg in messages[:10]])


def format_affected_services(services) -> str:
    """Format affected services list for prompt."""
    if not services:
        return "Not specified"
    
    return ", ".join(services)
