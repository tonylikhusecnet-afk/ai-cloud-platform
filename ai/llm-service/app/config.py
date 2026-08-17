import os


class Settings:

    APP_NAME = os.getenv(
        "APP_NAME",
        "AI LLM Service"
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

    LLM_PROVIDER = os.getenv(
        "LLM_PROVIDER",
        "ollama"
    )

    LLM_MODEL = os.getenv(
        "LLM_MODEL",
        "qwen3"
    )

    OLLAMA_BASE_URL = os.getenv(
        "OLLAMA_BASE_URL",
        "http://ollama:11434"
    )

    OPENAI_BASE_URL = os.getenv(
        "OPENAI_BASE_URL",
        "https://api.openai.com/v1"
    )

    OPENAI_API_KEY = os.getenv(
        "OPENAI_API_KEY",
        ""
    )

    LLM_TEMPERATURE = float(
        os.getenv(
            "LLM_TEMPERATURE",
            "0.2"
        )
    )

    LLM_MAX_TOKENS = int(
        os.getenv(
            "LLM_MAX_TOKENS",
            "2048"
        )
    )


settings = Settings()