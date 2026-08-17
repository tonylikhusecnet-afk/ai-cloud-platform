import logging

from fastapi import (
    FastAPI,
    File,
    HTTPException,
    UploadFile
)

from fastapi.responses import JSONResponse

from .config import settings
from .models import OCRResponse
from .ocr import OCRProcessor


logging.basicConfig(
    level=logging.INFO
)

logger = logging.getLogger(
    __name__
)


app = FastAPI(
    title=settings.APP_NAME,
    version=settings.APP_VERSION,
    description="AI OCR service for document processing."
)


ocr_processor = OCRProcessor(
    language=settings.OCR_LANGUAGE
)


@app.get("/")
async def root():

    return {
        "service": settings.APP_NAME,
        "version": settings.APP_VERSION,
        "status": "UP"
    }


@app.get("/health")
async def health():

    return {
        "status": "UP",
        "service": "ocr-service"
    }


@app.get("/ready")
async def ready():

    return {
        "status": "READY"
    }


@app.post(
    "/api/v1/ocr",
    response_model=OCRResponse
)
async def perform_ocr(
    file: UploadFile = File(...)
):

    if not file.filename:

        raise HTTPException(
            status_code=400,
            detail="Filename is required."
        )

    content = await file.read()

    max_size = (
        settings.MAX_FILE_SIZE_MB
        * 1024
        * 1024
    )

    if len(content) > max_size:

        raise HTTPException(
            status_code=413,
            detail=(
                f"File exceeds "
                f"{settings.MAX_FILE_SIZE_MB} MB."
            )
        )

    try:

        logger.info(
            "Processing OCR file: %s",
            file.filename
        )

        text, blocks, pages = (
            ocr_processor.process_file(
                file.filename,
                content
            )
        )

        logger.info(
            "OCR completed: %s",
            file.filename
        )

        return OCRResponse(
            success=True,
            filename=file.filename,
            text=text,
            blocks=blocks,
            pages=pages,
            language=settings.OCR_LANGUAGE
        )

    except Exception as exc:

        logger.exception(
            "OCR failed."
        )

        return JSONResponse(
            status_code=500,
            content={
                "success": False,
                "filename": file.filename,
                "text": "",
                "blocks": [],
                "pages": 0,
                "language": settings.OCR_LANGUAGE,
                "error": str(exc)
            }
        )