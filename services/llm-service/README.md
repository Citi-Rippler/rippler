# Rippler LLM Service

LLM-powered impact analysis service for code changes in microservice architectures.

## Features

- **Multiple LLM Providers**: OpenAI GPT-4o-mini, Anthropic Claude, and local models (optional)
- **Smart Fallback**: Automatically falls back to available providers based on API keys
- **Caching**: Redis-based caching for improved performance
- **Retry Logic**: Automatic retry with exponential backoff for API failures
- **Comprehensive Analysis**: Generates impact scores, affected services, stakeholders, and recommendations
- **Test Mode**: Deterministic mode for CI/CD pipelines
- **Performance Optimized**: Returns results within 10 seconds for typical PRs

## Quick Start

### Installation

```bash
# Install core dependencies (OpenAI/Anthropic)
pip install -r requirements.txt

# Optional: Install local model support (adds ~2GB)
pip install -r requirements-local.txt
```

### Configuration

Create a `.env` file (or set environment variables):

```bash
# Use OpenAI (recommended for production)
LLM_PROVIDER=openai
OPENAI_API_KEY=your-key-here

# Or use Anthropic
LLM_PROVIDER=anthropic
ANTHROPIC_API_KEY=your-key-here

# Or use local models (no API key needed, but requires requirements-local.txt)
LLM_PROVIDER=local

# Redis (for caching)
REDIS_URL=redis://localhost:6379
```

### Run the Service

```bash
# Local development
uvicorn app.main:app --reload

# Or with Docker
docker build -t llm-service .
docker run -p 8002:8002 -e OPENAI_API_KEY=your-key llm-service
```

## Architecture

```
llm-service/
├── app/
│   ├── api/           # FastAPI routes
│   ├── config/        # Configuration and settings
│   ├── models/        # Pydantic models
│   ├── services/      # Business logic and LLM providers
│   └── utils/         # Helper functions and prompts
├── tests/             # Unit and integration tests
├── Dockerfile         # Container definition
└── requirements.txt   # Python dependencies
```

## Configuration

Environment variables:

```bash
# LLM Provider (openai, anthropic, or local)
LLM_PROVIDER=openai

# OpenAI Configuration
OPENAI_API_KEY=your-key-here
OPENAI_MODEL=gpt-4o-mini

# Anthropic Configuration
ANTHROPIC_API_KEY=your-key-here
ANTHROPIC_MODEL=claude-3-haiku-20240307

# Local Model Configuration
LOCAL_MODEL_NAME=microsoft/phi-2
LOCAL_MODEL_DEVICE=cpu

# Redis Configuration
REDIS_URL=redis://localhost:6379
CACHE_TTL=3600

# Performance Settings
MAX_RETRIES=3
TIMEOUT=30
```

## API Endpoints

### POST /api/v1/analyze

Analyze code changes and generate impact report.

**Request:**
```json
{
  "repository": "org/repo",
  "pull_request_number": 123,
  "branch": "feature/new-feature",
  "base_branch": "main",
  "files_changed": [
    {
      "path": "src/main.py",
      "additions": 10,
      "deletions": 5,
      "changes": 15
    }
  ],
  "dependencies": [
    {
      "name": "fastapi",
      "version": "0.104.1",
      "ecosystem": "pip"
    }
  ],
  "commit_messages": [
    "feat: add new feature"
  ],
  "description": "Add new feature",
  "affected_services": ["api-service"],
  "test_mode": false
}
```

**Response:**
```json
{
  "analysis_id": "uuid",
  "timestamp": "2024-01-01T00:00:00Z",
  "repository": "org/repo",
  "pull_request_number": 123,
  "summary": "Brief summary of changes",
  "context": "Detailed context",
  "overall_impact": {
    "level": "medium",
    "score": 0.6,
    "confidence": 0.8,
    "rationale": "Explanation"
  },
  "affected_services": [
    {
      "name": "api-service",
      "impact_level": "medium",
      "confidence": 0.8,
      "reason": "Direct changes",
      "affected_components": ["routes"]
    }
  ],
  "stakeholders": [
    {
      "name": "Backend Team",
      "role": "Owners",
      "reason": "Code changes",
      "priority": "high"
    }
  ],
  "recommendations": [
    {
      "category": "testing",
      "priority": "high",
      "action": "Run integration tests",
      "rationale": "Ensure compatibility"
    }
  ],
  "confidence_score": 0.8,
  "processing_time_ms": 1500,
  "llm_provider": "openai",
  "model_used": "gpt-4o-mini"
}
```

### GET /health

Health check endpoint.

**Response:**
```json
{
  "status": "healthy",
  "service": "llm-service",
  "version": "1.0.0",
  "timestamp": "2024-01-01T00:00:00Z"
}
```

## Usage

### With Docker

```bash
# Build
docker build -t llm-service .

# Run
docker run -p 8002:8002 \
  -e OPENAI_API_KEY=your-key \
  -e LLM_PROVIDER=openai \
  -e REDIS_URL=redis://redis:6379 \
  llm-service
```

### Local Development

```bash
# Install dependencies
pip install -r requirements.txt
pip install -r requirements-dev.txt

# Run service
uvicorn app.main:app --host 0.0.0.0 --port 8002 --reload

# Run tests
pytest tests/ -v --cov=app
```

## LLM Providers

### OpenAI GPT-4o-mini

- **Pros**: Fast, high-quality responses, structured output support
- **Cons**: Requires API key, costs money
- **Use case**: Production deployments with budget

### Anthropic Claude

- **Pros**: High-quality analysis, good at following instructions
- **Cons**: Requires API key, costs money
- **Use case**: Alternative to OpenAI with different strengths

### Local Models (Hugging Face)

- **Pros**: Free, no API keys, works offline
- **Cons**: Slower, requires more resources, lower quality
- **Use case**: Development, testing, cost-sensitive deployments

Supported local models:
- `microsoft/phi-2` (recommended, 2.7B parameters)
- `google/flan-t5-base` (smaller, faster)
- Any Hugging Face model compatible with `AutoModelForCausalLM`

## Performance

- **OpenAI**: ~1-3 seconds per analysis
- **Anthropic**: ~2-4 seconds per analysis
- **Local Model**: ~5-15 seconds per analysis (CPU), ~2-5 seconds (GPU)

Caching improves repeat queries to <100ms.

## Testing

```bash
# Run all tests
pytest tests/ -v

# Run with coverage
pytest tests/ -v --cov=app --cov-report=html

# Run specific test file
pytest tests/test_api.py -v
```

## Integration

### With Dependency Graph Engine

The LLM service is designed to integrate with the dependency-graph-engine:

```python
import httpx

async def get_impact_analysis(pr_data):
    async with httpx.AsyncClient() as client:
        response = await client.post(
            "http://llm-service:8002/api/v1/analyze",
            json={
                "repository": pr_data["repository"],
                "pull_request_number": pr_data["pr_number"],
                "branch": pr_data["branch"],
                "files_changed": pr_data["files"],
                "affected_services": pr_data["affected_services"]
            }
        )
        return response.json()
```

### With WebSocket Service

The analysis report can be sent to WebSocket clients for real-time updates:

```python
analysis_report = await llm_service.analyze(request)
await websocket.send_json({
    "type": "impact_analysis",
    "data": analysis_report.model_dump()
})
```

### With GitHub PR Comments

Format the analysis as a GitHub comment:

```python
def format_pr_comment(report):
    return f"""## 🌊 Impact Analysis

**Summary**: {report.summary}

### Overall Impact: {report.overall_impact.level.upper()}
{report.overall_impact.rationale}

### Affected Services
{format_services(report.affected_services)}

### Recommendations
{format_recommendations(report.recommendations)}

---
*Analysis powered by {report.llm_provider} ({report.model_used})*
"""
```

## Security

- API keys should be stored in environment variables or secrets management
- Use HTTPS in production
- Implement rate limiting for public-facing endpoints
- Sanitize user input before sending to LLMs
- Cache results to reduce API costs

## License

MIT
