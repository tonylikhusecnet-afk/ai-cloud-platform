import os


class Settings:
    APP_NAME: str = os.getenv(
        "APP_NAME",
        "AI OCR Service"
    )

    APP_VERSION: str = os.getenv(
        "APP_VERSION",
        "1.0.0"
    )

    HOST: str = os.getenv(
        "HOST",
        "0.0.0.0"
    )

    PORT: int = int(
        os.getenv(
            "PORT",
            "8000"
        )
    )

    OCR_LANGUAGE: str = os.getenv(
        "OCR_LANGUAGE",
        "eng"
    )

    MAX_FILE_SIZE_MB: int = int(
        os.getenv(
            "MAX_FILE_SIZE_MB",
            "50"
        )
    )


settings = Settings()