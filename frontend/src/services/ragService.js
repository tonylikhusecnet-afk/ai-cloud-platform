import api from "./api";

export const ragService = {

  async ask(question) {

    const response =
      await api.post(
        "/rag/query",
        {
          question
        }
      );

    return response.data;
  }

};