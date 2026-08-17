from typing import List, Optional

from pydantic import BaseModel, Field


class ChatMessage(BaseModel):

    role: str

    content: str


class ChatRequest(BaseModel):

    message: str = Field(
        ...,
        min_length=1
    )

    system_prompt: Optional[str] = None


class ChatResponse(BaseModel):

    success: bool

    model: str

    answer: str


class RAGRequest(BaseModel):

    question: str = Field(
        ...,
        min_length=1
    )

    context: List[str] = Field(
        default_factory=list
    )

    system_prompt: Optional[str] = None


class RAGResponse(BaseModel):

    success: bool

    model: str

    answer: str

    sources_used: int