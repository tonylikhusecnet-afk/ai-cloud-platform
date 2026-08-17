from typing import List

from pydantic import BaseModel, Field


class EmbeddingRequest(BaseModel):

    text: str = Field(
        ...,
        min_length=1
    )


class BatchEmbeddingRequest(BaseModel):

    texts: List[str] = Field(
        ...,
        min_length=1
    )


class EmbeddingResponse(BaseModel):

    success: bool

    model: str

    dimension: int

    embedding: List[float]


class BatchEmbeddingResponse(BaseModel):

    success: bool

    model: str

    dimension: int

    embeddings: List[List[float]]