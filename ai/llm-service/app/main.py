import logging

from fastapi import (
    FastAPI,
    HTTPException
)

from .config import settings
from .llm import (
    LLMClient,
    build_rag_prompt
)
from .models import (
    ChatRequest,
    ChatResponse,
    RAGRequest,
    RAGResponse
)


logging.basicConfig(
    level=logging.INFO
)

logger = logging.getLogger(
    __name__
)


app = FastAPI(
    title=settings.APP_NAME,
    version=settings.APP_VERSION,
    description="LLM generation service."
)


llm_client = LLMClient()


@app.get("/")
async def root():

    return {
        "service": settings.APP_NAME,
        "version": settings.APP_VERSION,
        "status": "UP",
        "provider": settings.LLM_PROVIDER,
        "model": settings.LLM_MODEL
    }


@app.get("/health")
async def health():

    return {
        "status": "UP",
        "service": "llm-service",
        "provider": settings.LLM_PROVIDER,
        "model": settings.LLM_MODEL
    }


@app.get("/ready")
async def ready():

    return {
        "status": "READY",
        "provider": settings.LLM_PROVIDER,
        "model": settings.LLM_MODEL
    }


@app.post(
    "/api/v1/chat",
    response_model=ChatResponse
)
async def chat(
    request: ChatRequest
):

    try:

        answer = await llm_client.generate(
            prompt=request.message,
            system_prompt=request.system_prompt
        )

        return ChatResponse(
            success=True,
            model=settings.LLM_MODEL,
            answer=answer
        )

    except Exception as exc:

        logger.exception(
            "LLM request failed."
        )

        raise HTTPException(
            status_code=500,
            detail=str(exc)
        ) from exc


@app.post(
    "/api/v1/rag",
    response_model=RAGResponse
)
async def rag(
    request: RAGRequest
):

    try:

        prompt = build_rag_prompt(
            question=request.question,
            context=request.context
        )

        answer = await llm_client.generate(
            prompt=prompt,
            system_prompt=request.system_prompt
        )

        return RAGResponse(
            success=True,
            model=settings.LLM_MODEL,
            answer=answer,
            sources_used=len(
                request.context
            )
        )

    except Exception as exc:

        logger.exception(
            "RAG generation failed."
        )

        raise HTTPException(
            status_code=500,
            detail=str(exc)
        ) from exc