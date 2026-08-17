import logging

from fastapi import FastAPI, HTTPException

from .config import settings
from .embedding import EmbeddingModel
from .models import (
    BatchEmbeddingRequest,
    BatchEmbeddingResponse,
    EmbeddingRequest,
    EmbeddingResponse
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
    description="Text embedding service for RAG."
)


model = None


@app.on_event("startup")
async def startup():

    global model

    logger.info(
        "Loading embedding model: %s",
        settings.MODEL_NAME
    )

    model = EmbeddingModel()

    logger.info(
        "Embedding model loaded. Dimension=%s",
        model.dimension
    )


@app.get("/")
async def root():

    return {
        "service": settings.APP_NAME,
        "version": settings.APP_VERSION,
        "status": "UP",
        "model": settings.MODEL_NAME
    }


@app.get("/health")
async def health():

    return {
        "status": "UP",
        "service": "embedding-service"
    }


@app.get("/ready")
async def ready():

    if model is None:

        raise HTTPException(
            status_code=503,
            detail="Embedding model is not ready."
        )

    return {
        "status": "READY",
        "model": settings.MODEL_NAME,
        "dimension": model.dimension
    }


@app.post(
    "/api/v1/embeddings",
    response_model=EmbeddingResponse
)
async def create_embedding(
    request: EmbeddingRequest
):

    if model is None:

        raise HTTPException(
            status_code=503,
            detail="Embedding model is not ready."
        )

    vector = model.encode(
        request.text
    )

    return EmbeddingResponse(
        success=True,
        model=settings.MODEL_NAME,
        dimension=len(vector),
        embedding=vector
    )


@app.post(
    "/api/v1/embeddings/batch",
    response_model=BatchEmbeddingResponse
)
async def create_batch_embeddings(
    request: BatchEmbeddingRequest
):

    if model is None:

        raise HTTPException(
            status_code=503,
            detail="Embedding model is not ready."
        )

    vectors = model.encode_batch(
        request.texts
    )

    dimension = (
        len(vectors[0])
        if vectors
        else 0
    )

    return BatchEmbeddingResponse(
        success=True,
        model=settings.MODEL_NAME,
        dimension=dimension,
        embeddings=vectors
    )