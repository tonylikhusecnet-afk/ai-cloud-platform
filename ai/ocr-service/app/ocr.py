import io
import os
from typing import List, Tuple

import cv2
import numpy as np
import pytesseract

from PIL import Image

from .models import OCRBlock


class OCRProcessor:
    """
    OCR processing component.

    Supports:
      - PNG
      - JPG/JPEG
      - PDF
      - basic image preprocessing
      - Tesseract OCR
    """

    def __init__(self, language: str = "eng"):
        self.language = language

    def process_image(
        self,
        image: Image.Image
    ) -> Tuple[str, List[OCRBlock]]:

        image = image.convert("RGB")

        image_array = np.array(image)

        gray = cv2.cvtColor(
            image_array,
            cv2.COLOR_RGB2GRAY
        )

        # Remove noise.
        gray = cv2.GaussianBlur(
            gray,
            (3, 3),
            0
        )

        # Adaptive threshold.
        processed = cv2.threshold(
            gray,
            0,
            255,
            cv2.THRESH_BINARY +
            cv2.THRESH_OTSU
        )[1]

        data = pytesseract.image_to_data(
            processed,
            lang=self.language,
            output_type=pytesseract.Output.DICT
        )

        blocks: List[OCRBlock] = []

        text_parts: List[str] = []

        for index, text in enumerate(
            data["text"]
        ):

            text = text.strip()

            if not text:
                continue

            try:
                confidence = float(
                    data["conf"][index]
                )
            except (
                ValueError,
                TypeError
            ):
                confidence = 0.0

            # Tesseract may return -1 for invalid confidence.
            if confidence < 0:
                confidence = 0.0

            block = OCRBlock(
                text=text,
                confidence=confidence / 100.0,
                page=1
            )

            blocks.append(block)

            text_parts.append(text)

        full_text = " ".join(
            text_parts
        )

        return full_text, blocks

    def process_file(
        self,
        filename: str,
        content: bytes
    ) -> Tuple[str, List[OCRBlock], int]:

        extension = os.path.splitext(
            filename
        )[1].lower()

        if extension == ".pdf":

            return self._process_pdf(
                content
            )

        image = Image.open(
            io.BytesIO(content)
        )

        text, blocks = self.process_image(
            image
        )

        return text, blocks, 1

    def _process_pdf(
        self,
        content: bytes
    ):

        try:

            from pdf2image import convert_from_bytes

        except ImportError as exc:

            raise RuntimeError(
                "pdf2image is not installed."
            ) from exc

        pages = convert_from_bytes(
            content,
            dpi=200
        )

        all_text = []

        all_blocks = []

        for page_number, page in enumerate(
            pages,
            start=1
        ):

            text, blocks = self.process_image(
                page
            )

            for block in blocks:

                block.page = page_number

            all_text.append(text)

            all_blocks.extend(
                blocks
            )

        return (
            "\n".join(all_text),
            all_blocks,
            len(pages)
        )