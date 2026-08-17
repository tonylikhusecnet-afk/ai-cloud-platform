from typing import List

from sentence_transformers import (
    SentenceTransformer
)

from .config import settings


class EmbeddingModel:

    def __init__(self):

        self.model = SentenceTransformer(
            settings.MODEL_NAME,
            device=settings.DEVICE
        )

    @property
    def dimension(self) -> int:

        return self.model.get_sentence_embedding_dimension()

    def encode(
        self,
        text: str
    ) -> List[float]:

        vector = self.model.encode(
            text,
            normalize_embeddings=True
        )

        return vector.tolist()

    def encode_batch(
        self,
        texts: List[str]
    ) -> List[List[float]]:

        vectors = self.model.encode(
            texts,
            normalize_embeddings=True
        )

        return vectors.tolist()