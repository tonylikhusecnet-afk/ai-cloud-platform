import os


class Settings:

    APP_NAME = os.getenv(
        "APP_NAME",
        "AI Embedding Service"
    )

    APP_VERSION = os.getenv(
        "APP_VERSION",
        "1.0.0"
    )

    HOST = os.getenv(
        "HOST",
        "0.0.0.0"
    )

    PORT = int(
        os.getenv(
            "PORT",
            "8000"
        )
    )

    MODEL_NAME = os.getenv(
        "EMBEDDING_MODEL",
        "sentence-transformers/all-MiniLM-L6-v2"
    )

    DEVICE = os.getenv(
        "DEVICE",
        "cpu"
    )


settings = Settings()