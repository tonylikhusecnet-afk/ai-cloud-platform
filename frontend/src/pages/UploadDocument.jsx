import {
  useState
} from "react";

import {
  useNavigate
} from "react-router-dom";

import {
  documentService
} from "../services/documentService";

function UploadDocument() {

  const navigate =
    useNavigate();

  const [
    file,
    setFile
  ] = useState(null);

  const [
    uploading,
    setUploading
  ] = useState(false);

  const [
    error,
    setError
  ] = useState("");

  const [
    success,
    setSuccess
  ] = useState("");

  function handleFileChange(event) {

    setFile(
      event.target.files[0]
    );

    setError("");

    setSuccess("");

  }

  async function handleSubmit(event) {

    event.preventDefault();

    if (!file) {

      setError(
        "Please select a document."
      );

      return;
    }

    try {

      setUploading(true);

      await documentService.upload(
        file
      );

      setSuccess(
        "Document uploaded successfully."
      );

      setTimeout(() => {

        navigate(
          "/documents"
        );

      }, 1000);

    } catch (err) {

      setError(
        err.response?.data?.message ||
        "Document upload failed."
      );

    } finally {

      setUploading(false);

    }
  }

  return (
    <div>

      <div className="page-header">

        <div>

          <h1>
            Upload Document
          </h1>

          <p>
            Upload a document for OCR,
            embedding and RAG processing.
          </p>

        </div>

      </div>

      <div className="card upload-card">

        <form
          onSubmit={handleSubmit}
        >

          <label>
            Document
          </label>

          <input
            type="file"
            accept=".pdf,.png,.jpg,.jpeg,.docx"
            onChange={
              handleFileChange
            }
          />

          {file && (

            <div className="selected-file">

              Selected:

              <strong>
                {file.name}
              </strong>

            </div>

          )}

          {error && (

            <div className="error-message">
              {error}
            </div>

          )}

          {success && (

            <div className="success-message">
              {success}
            </div>

          )}

          <button
            className="button"
            type="submit"
            disabled={uploading}
          >

            {uploading
              ? "Uploading..."
              : "Upload Document"}

          </button>

        </form>

      </div>

    </div>
  );
}

export default UploadDocument;