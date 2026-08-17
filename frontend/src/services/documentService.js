import api from "./api";

export const documentService = {

  async getDocuments() {

    const response =
      await api.get("/documents");

    return response.data;
  },

  async getDocument(id) {

    const response =
      await api.get(`/documents/${id}`);

    return response.data;
  },

  async upload(file) {

    const formData =
      new FormData();

    formData.append(
      "file",
      file
    );

    const response =
      await api.post(
        "/documents/upload",
        formData,
        {
          headers: {
            "Content-Type":
              "multipart/form-data"
          }
        }
      );

    return response.data;
  },

  async delete(id) {

    await api.delete(
      `/documents/${id}`
    );

  }

};