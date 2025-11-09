"""API routes for the LLM service."""
import logging
from datetime import datetime
from fastapi import APIRouter, HTTPException, status
from ..models import ChangeAnalysisRequest, AnalysisReport, HealthResponse
from ..services import AnalysisService
from ..config import settings

logger = logging.getLogger(__name__)

router = APIRouter()

# Global service instance
analysis_service = AnalysisService()


@router.post(
    "/api/v1/analyze",
    response_model=AnalysisReport,
    status_code=status.HTTP_200_OK,
    summary="Analyze code changes",
    description="Perform LLM-powered impact analysis on code changes"
)
async def analyze_changes(request: ChangeAnalysisRequest) -> AnalysisReport:
    """
    Analyze code changes and generate impact report.
    
    Args:
        request: Analysis request with change information
        
    Returns:
        Complete analysis report
        
    Raises:
        HTTPException: If analysis fails
    """
    try:
        logger.info(
            f"Analyzing PR #{request.pull_request_number} "
            f"in {request.repository}"
        )
        
        report = await analysis_service.analyze(request)
        
        return report
    except Exception as e:
        logger.error(f"Analysis failed: {e}", exc_info=True)
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Analysis failed: {str(e)}"
        )


@router.get(
    "/health",
    response_model=HealthResponse,
    status_code=status.HTTP_200_OK,
    summary="Health check",
    description="Check service health and LLM provider status"
)
async def health_check() -> HealthResponse:
    """
    Health check endpoint.
    
    Returns:
        Health status information
    """
    health_data = await analysis_service.health_check()
    
    return HealthResponse(
        status=health_data["status"],
        service=settings.service_name,
        version=settings.service_version,
        timestamp=datetime.utcnow()
    )


@router.get(
    "/api/v1/health",
    response_model=HealthResponse,
    status_code=status.HTTP_200_OK,
    summary="API health check",
    description="Detailed health check with component status"
)
async def api_health_check() -> HealthResponse:
    """
    Detailed API health check.
    
    Returns:
        Health status with component details
    """
    return await health_check()
