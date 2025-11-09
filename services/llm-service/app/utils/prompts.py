"""Prompt templates for LLM analysis."""

IMPACT_ANALYSIS_PROMPT = """You are an expert software engineer performing impact analysis on code changes in a microservice architecture.

Given the following information about a Pull Request:

Repository: {repository}
PR Number: #{pull_request_number}
Branch: {branch} -> {base_branch}
Description: {description}

Files Changed ({num_files}):
{files_summary}

Dependencies Changed:
{dependencies_summary}

Commit Messages:
{commit_messages}

Known Affected Services:
{affected_services}

Please analyze this change and provide a comprehensive impact assessment in the following JSON format:

{{
  "summary": "Brief 2-3 sentence summary of the changes",
  "context": "Detailed context about what these changes do and why",
  "overall_impact": {{
    "level": "low|medium|high|critical",
    "score": 0.0-1.0,
    "confidence": 0.0-1.0,
    "rationale": "Explanation of the impact level"
  }},
  "affected_services": [
    {{
      "name": "service-name",
      "impact_level": "low|medium|high|critical",
      "confidence": 0.0-1.0,
      "reason": "Why this service is affected",
      "affected_components": ["component1", "component2"]
    }}
  ],
  "stakeholders": [
    {{
      "name": "Team or person name",
      "role": "Role or responsibility",
      "reason": "Why they should be notified",
      "priority": "low|medium|high"
    }}
  ],
  "recommendations": [
    {{
      "category": "testing|deployment|monitoring|communication|rollback",
      "priority": "low|medium|high",
      "action": "Specific action to take",
      "rationale": "Why this action is recommended"
    }}
  ]
}}

Consider:
- Code complexity and scope of changes
- Number of services potentially affected
- Risk of breaking changes
- Testing requirements
- Deployment considerations
- Monitoring needs

Be specific and actionable in your recommendations.
"""

SIMPLIFIED_ANALYSIS_PROMPT = """Analyze this code change:

Repository: {repository}
PR: #{pull_request_number}
Files: {num_files} changed
{files_summary}

Provide impact analysis as JSON with: summary, impact level (low/medium/high/critical), affected services, stakeholders, and recommendations."""
