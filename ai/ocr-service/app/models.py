from typing import List, Optional

from pydantic import BaseModel


class OCRBlock(BaseModel):
    text: str
    confidence: float
    page: int = 1


class OCRResponse(BaseModel):
    success: bool
    filename: str
    text: str
    blocks: List[OCRBlock]
    pages: int
    language: str
    error: Optional[str] = None