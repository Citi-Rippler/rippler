"""Example integration with dependency-graph-engine service."""
import httpx
import asyncio
from typing import Dict, Any, List


class LLMServiceClient:
    """Client for interacting with the LLM service."""
    
    def __init__(self, base_url: str = "http://llm-service:8002"):
        """Initialize client."""
        self.base_url = base_url
        self.client = httpx.AsyncClient(timeout=30.0)
    
    async def analyze_impact(
        self,
        repository: str,
        pr_number: int,
        branch: str,
        files_changed: List[Dict[str, Any]],
        affected_services: List[str] = None,
        dependencies: List[Dict[str, Any]] = None,
        commit_messages: List[str] = None,
        description: str = None,
    ) -> Dict[str, Any]:
        """
        Analyze impact of code changes.
        
        Args:
            repository: Repository name
            pr_number: Pull request number
            branch: Feature branch name
            files_changed: List of changed files with additions/deletions
            affected_services: List of affected service names
            dependencies: List of dependency changes
            commit_messages: List of commit messages
            description: PR description
            
        Returns:
            Analysis report as dictionary
        """
        request_data = {
            "repository": repository,
            "pull_request_number": pr_number,
            "branch": branch,
            "files_changed": files_changed,
        }
        
        if affected_services:
            request_data["affected_services"] = affected_services
        if dependencies:
            request_data["dependencies"] = dependencies
        if commit_messages:
            request_data["commit_messages"] = commit_messages
        if description:
            request_data["description"] = description
        
        response = await self.client.post(
            f"{self.base_url}/api/v1/analyze",
            json=request_data
        )
        response.raise_for_status()
        return response.json()
    
    async def health_check(self) -> Dict[str, Any]:
        """Check service health."""
        response = await self.client.get(f"{self.base_url}/health")
        response.raise_for_status()
        return response.json()
    
    async def close(self):
        """Close client connection."""
        await self.client.aclose()


def format_for_github_comment(report: Dict[str, Any]) -> str:
    """
    Format analysis report for GitHub PR comment.
    
    Args:
        report: Analysis report from LLM service
        
    Returns:
        Formatted markdown comment
    """
    impact_emoji = {
        "low": "🟢",
        "medium": "🟡",
        "high": "🟠",
        "critical": "🔴"
    }
    
    overall_impact = report["overall_impact"]
    emoji = impact_emoji.get(overall_impact["level"], "⚪")
    
    comment = f"""## 🌊 Rippler Impact Analysis

### Summary
{report['summary']}

### Overall Impact: {emoji} {overall_impact['level'].upper()}
**Confidence**: {overall_impact['confidence']*100:.0f}%

{overall_impact['rationale']}

"""
    
    if report['affected_services']:
        comment += "### 🎯 Affected Services\n\n"
        for service in report['affected_services']:
            service_emoji = impact_emoji.get(service['impact_level'], "⚪")
            comment += f"- {service_emoji} **{service['name']}** ({service['impact_level']})\n"
            comment += f"  - {service['reason']}\n"
            if service['affected_components']:
                comment += f"  - Components: {', '.join(service['affected_components'])}\n"
        comment += "\n"
    
    if report['stakeholders']:
        comment += "### 👥 Stakeholders to Notify\n\n"
        for stakeholder in report['stakeholders']:
            priority_badge = f"[{stakeholder['priority'].upper()}]"
            comment += f"- {priority_badge} **{stakeholder['name']}** - {stakeholder['role']}\n"
            comment += f"  - {stakeholder['reason']}\n"
        comment += "\n"
    
    if report['recommendations']:
        comment += "### 💡 Recommendations\n\n"
        high_priority = [r for r in report['recommendations'] if r['priority'] == 'high']
        medium_priority = [r for r in report['recommendations'] if r['priority'] == 'medium']
        low_priority = [r for r in report['recommendations'] if r['priority'] == 'low']
        
        for priority_list, priority_name in [
            (high_priority, "High Priority"),
            (medium_priority, "Medium Priority"),
            (low_priority, "Low Priority")
        ]:
            if priority_list:
                comment += f"**{priority_name}**\n"
                for rec in priority_list:
                    comment += f"- **{rec['action']}**\n"
                    comment += f"  - {rec['rationale']}\n"
                comment += "\n"
    
    comment += f"""---
<details>
<summary>📊 Analysis Details</summary>

- **Analysis ID**: `{report['analysis_id']}`
- **Processing Time**: {report['processing_time_ms']}ms
- **Confidence Score**: {report['confidence_score']*100:.0f}%
- **LLM Provider**: {report['llm_provider']} ({report['model_used']})

</details>
"""
    
    return comment


if __name__ == "__main__":
    print("Example integration code for dependency-graph-engine")
    print("Import LLMServiceClient and use analyze_impact() method")
