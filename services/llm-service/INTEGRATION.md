# LLM Service Integration Guide

This guide shows how to integrate the LLM service with other Rippler services.

## Integration with Dependency Graph Engine

The dependency-graph-engine service analyzes code changes and identifies affected services. The LLM service enhances this with natural language analysis and recommendations.

### Architecture Flow

```
GitHub Webhook → Webhook Handler → Dependency Graph Engine → LLM Service → WebSocket/Notification
```

### Example Integration

```python
# In dependency-graph-engine/src/analyzer.py

import httpx
from typing import Dict, List, Any

class DependencyGraphAnalyzer:
    def __init__(self):
        self.llm_service_url = "http://llm-service:8002"
        
    async def analyze_pr(self, pr_data: Dict[str, Any]) -> Dict[str, Any]:
        """
        Analyze PR and get both graph analysis and LLM insights.
        """
        # 1. Perform dependency graph analysis
        graph_analysis = await self.analyze_dependencies(pr_data)
        
        # 2. Get LLM-powered impact analysis
        llm_analysis = await self.get_llm_analysis(
            pr_data=pr_data,
            affected_services=graph_analysis["affected_services"]
        )
        
        # 3. Combine results
        return {
            "pr_number": pr_data["pr_number"],
            "repository": pr_data["repository"],
            "graph_analysis": graph_analysis,
            "llm_analysis": llm_analysis,
            "combined_impact_score": self.calculate_combined_impact(
                graph_analysis, llm_analysis
            )
        }
    
    async def get_llm_analysis(
        self, 
        pr_data: Dict[str, Any],
        affected_services: List[str]
    ) -> Dict[str, Any]:
        """
        Call LLM service for natural language impact analysis.
        """
        async with httpx.AsyncClient(timeout=30.0) as client:
            request_data = {
                "repository": pr_data["repository"],
                "pull_request_number": pr_data["pr_number"],
                "branch": pr_data["head_branch"],
                "base_branch": pr_data["base_branch"],
                "files_changed": [
                    {
                        "path": f["path"],
                        "additions": f["additions"],
                        "deletions": f["deletions"],
                        "changes": f["additions"] + f["deletions"]
                    }
                    for f in pr_data["files"]
                ],
                "affected_services": affected_services,
                "dependencies": pr_data.get("dependencies", []),
                "commit_messages": pr_data.get("commit_messages", []),
                "description": pr_data.get("description", "")
            }
            
            try:
                response = await client.post(
                    f"{self.llm_service_url}/api/v1/analyze",
                    json=request_data
                )
                response.raise_for_status()
                return response.json()
            except Exception as e:
                # Gracefully handle LLM service errors
                print(f"LLM service error: {e}")
                return self.get_fallback_analysis()
    
    def calculate_combined_impact(
        self,
        graph_analysis: Dict[str, Any],
        llm_analysis: Dict[str, Any]
    ) -> float:
        """
        Combine graph-based and LLM-based impact scores.
        """
        graph_score = graph_analysis.get("impact_score", 0.5)
        llm_score = llm_analysis.get("overall_impact", {}).get("score", 0.5)
        
        # Weight: 60% graph analysis, 40% LLM analysis
        return 0.6 * graph_score + 0.4 * llm_score
```

## Integration with WebSocket Service

The WebSocket service pushes real-time updates to connected clients (UI, GitHub).

### Example WebSocket Handler

```python
# In api-gateway/src/websocket_handler.py

from fastapi import WebSocket
from typing import Dict, Any

class WebSocketHandler:
    async def send_impact_analysis(
        self,
        websocket: WebSocket,
        analysis: Dict[str, Any]
    ):
        """
        Send impact analysis to connected client.
        """
        message = {
            "type": "impact_analysis",
            "pr_number": analysis["pr_number"],
            "repository": analysis["repository"],
            "summary": analysis["llm_analysis"]["summary"],
            "impact_level": analysis["llm_analysis"]["overall_impact"]["level"],
            "affected_services": analysis["llm_analysis"]["affected_services"],
            "stakeholders": analysis["llm_analysis"]["stakeholders"],
            "recommendations": analysis["llm_analysis"]["recommendations"],
            "timestamp": analysis["llm_analysis"]["timestamp"]
        }
        
        await websocket.send_json(message)
```

## Integration with Notification Service

The notification service posts analysis as GitHub PR comments and sends emails.

### Example GitHub Comment Formatter

```python
# In notification-service/src/github_formatter.py

def format_github_comment(llm_analysis: Dict[str, Any]) -> str:
    """
    Format LLM analysis as GitHub PR comment.
    """
    impact_emoji = {
        "low": "🟢",
        "medium": "🟡",
        "high": "🟠",
        "critical": "🔴"
    }
    
    impact = llm_analysis["overall_impact"]
    emoji = impact_emoji[impact["level"]]
    
    comment = f"""## 🌊 Rippler Impact Analysis

### Summary
{llm_analysis['summary']}

### Overall Impact: {emoji} {impact['level'].upper()}
**Confidence**: {impact['confidence']*100:.0f}%

{impact['rationale']}

"""
    
    if llm_analysis['affected_services']:
        comment += "### 🎯 Affected Services\n\n"
        for service in llm_analysis['affected_services']:
            service_emoji = impact_emoji[service['impact_level']]
            comment += f"- {service_emoji} **{service['name']}** ({service['impact_level']})\n"
            comment += f"  - {service['reason']}\n"
            if service['affected_components']:
                components = ", ".join(service['affected_components'])
                comment += f"  - Components: {components}\n"
        comment += "\n"
    
    if llm_analysis['stakeholders']:
        comment += "### 👥 Stakeholders to Notify\n\n"
        stakeholders_by_priority = {
            'high': [],
            'medium': [],
            'low': []
        }
        for stakeholder in llm_analysis['stakeholders']:
            stakeholders_by_priority[stakeholder['priority']].append(stakeholder)
        
        for priority in ['high', 'medium', 'low']:
            if stakeholders_by_priority[priority]:
                comment += f"**{priority.capitalize()} Priority**\n"
                for s in stakeholders_by_priority[priority]:
                    comment += f"- **{s['name']}** ({s['role']}): {s['reason']}\n"
                comment += "\n"
    
    if llm_analysis['recommendations']:
        comment += "### 💡 Recommendations\n\n"
        recs_by_priority = {'high': [], 'medium': [], 'low': []}
        for rec in llm_analysis['recommendations']:
            recs_by_priority[rec['priority']].append(rec)
        
        for priority in ['high', 'medium', 'low']:
            if recs_by_priority[priority]:
                comment += f"**{priority.capitalize()} Priority**\n"
                for r in recs_by_priority[priority]:
                    comment += f"- **[{r['category'].upper()}]** {r['action']}\n"
                    comment += f"  - {r['rationale']}\n"
                comment += "\n"
    
    comment += f"""---
<details>
<summary>📊 Analysis Details</summary>

- **Analysis ID**: `{llm_analysis['analysis_id']}`
- **Processing Time**: {llm_analysis['processing_time_ms']}ms
- **Confidence Score**: {llm_analysis['confidence_score']*100:.0f}%
- **LLM Provider**: {llm_analysis['llm_provider']} ({llm_analysis['model_used']})

</details>
"""
    
    return comment


async def post_github_comment(
    github_token: str,
    repository: str,
    pr_number: int,
    llm_analysis: Dict[str, Any]
):
    """
    Post impact analysis as GitHub PR comment.
    """
    import httpx
    
    comment_body = format_github_comment(llm_analysis)
    
    async with httpx.AsyncClient() as client:
        response = await client.post(
            f"https://api.github.com/repos/{repository}/issues/{pr_number}/comments",
            headers={
                "Authorization": f"Bearer {github_token}",
                "Accept": "application/vnd.github.v3+json"
            },
            json={"body": comment_body}
        )
        response.raise_for_status()
        return response.json()
```

## Complete End-to-End Flow

### 1. Webhook Handler receives PR event
```python
# webhook-handler receives GitHub webhook
pr_event = {
    "repository": "myorg/myrepo",
    "pr_number": 123,
    "action": "opened"
}
```

### 2. Dependency Graph Engine analyzes
```python
# Fetch PR details and analyze
pr_details = await github_api.get_pr_details(pr_event)
graph_analysis = await dependency_analyzer.analyze(pr_details)
```

### 3. LLM Service generates insights
```python
# Call LLM service
llm_analysis = await llm_client.analyze_impact(
    pr_details, graph_analysis["affected_services"]
)
```

### 4. Combine and distribute results
```python
# Combine analyses
complete_analysis = {
    "graph": graph_analysis,
    "llm": llm_analysis,
    "combined_score": calculate_score(graph_analysis, llm_analysis)
}

# Send to WebSocket clients
await websocket_handler.broadcast(complete_analysis)

# Post to GitHub
await github_formatter.post_comment(llm_analysis)

# Send email notifications
if complete_analysis["combined_score"] > 0.7:
    await email_service.notify_stakeholders(llm_analysis["stakeholders"])
```

## Error Handling

### Graceful Degradation

If LLM service is unavailable, the system should still work:

```python
async def get_analysis_with_fallback(pr_data):
    try:
        # Try LLM service
        llm_analysis = await llm_service.analyze(pr_data)
    except Exception as e:
        logger.warning(f"LLM service unavailable: {e}")
        # Use simple rule-based analysis
        llm_analysis = {
            "summary": "Automated analysis unavailable",
            "overall_impact": {
                "level": "medium",
                "score": 0.5,
                "confidence": 0.5,
                "rationale": "LLM service unavailable"
            },
            "affected_services": [],
            "stakeholders": [],
            "recommendations": []
        }
    
    return llm_analysis
```

## Performance Optimization

### Caching Strategy

1. **LLM Service Internal Cache**: Redis cache with 1-hour TTL
2. **Dependency Graph Cache**: Cache graph analysis for PR+commit SHA
3. **Combined Cache**: Cache final analysis until PR is updated

### Parallel Processing

```python
# Process graph and LLM analysis in parallel
graph_task = asyncio.create_task(analyze_dependencies(pr_data))
# Wait for graph to complete before calling LLM (needs affected services)
graph_result = await graph_task
llm_task = asyncio.create_task(get_llm_analysis(pr_data, graph_result))
llm_result = await llm_task
```

## Testing Integration

### Integration Test Example

```python
@pytest.mark.integration
async def test_complete_pr_analysis_flow():
    # 1. Create test PR data
    pr_data = create_test_pr()
    
    # 2. Run dependency graph analysis
    graph_result = await dependency_analyzer.analyze(pr_data)
    assert len(graph_result["affected_services"]) > 0
    
    # 3. Get LLM analysis
    llm_result = await llm_service.analyze(
        pr_data, 
        graph_result["affected_services"]
    )
    assert llm_result["analysis_id"]
    assert llm_result["overall_impact"]["level"] in ["low", "medium", "high", "critical"]
    
    # 4. Format for GitHub
    comment = format_github_comment(llm_result)
    assert "Impact Analysis" in comment
    assert "Affected Services" in comment
```

## Monitoring

### Key Metrics to Track

1. **LLM Service**:
   - Analysis latency (p50, p95, p99)
   - Cache hit rate
   - Provider availability
   - Cost per analysis

2. **Integration**:
   - End-to-end latency (webhook → GitHub comment)
   - Analysis success rate
   - Fallback trigger rate

3. **Quality**:
   - User feedback on analysis accuracy
   - Stakeholder notification accuracy
   - Recommendation usefulness

## Environment Variables

Required environment variables across services:

```bash
# Dependency Graph Engine
GRAPH_ENGINE_URL=http://dependency-graph:8006
GRAPH_ENGINE_API_KEY=secret

# LLM Service
LLM_SERVICE_URL=http://llm-service:8002
OPENAI_API_KEY=sk-...
LLM_PROVIDER=openai

# Notification Service
GITHUB_TOKEN=ghp_...
SENDGRID_API_KEY=SG...

# Redis (shared)
REDIS_URL=redis://redis:6379
```

## Troubleshooting

### LLM Service Returns Empty Analysis

**Cause**: Invalid API key or model not accessible

**Solution**: Check `LLM_PROVIDER` and credentials, or use `local` provider

### High Latency

**Cause**: Cache misses or slow LLM provider

**Solution**: 
- Increase cache TTL
- Use faster model (gpt-4o-mini vs gpt-4)
- Add request timeout

### Inconsistent Results

**Cause**: Temperature too high or non-deterministic mode

**Solution**: Set `test_mode=true` for deterministic results in tests

## Additional Resources

- [LLM Service README](./README.md)
- [API Documentation](./docs/api.md)
- [Example Integration Code](./examples/integration_example.py)
