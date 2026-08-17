import {
  useEffect,
  useState
} from "react";

import {
  Link
} from "react-router-dom";

import {
  documentService
} from "../services/documentService";

import Loading from "../components/Loading";
import ErrorMessage from "../components/ErrorMessage";

function Documents() {

  const [
    documents,
    setDocuments
  ] = useState([]);

  const [
    loading,
    setLoading
  ] = useState(true);

  const [
    error,
    setError
  ] = useState("");

  useEffect(() => {

    loadDocuments();

  }, []);

  async function loadDocuments() {

    try {

      setLoading(true);

      const data =
        await documentService
          .getDocuments();

      setDocuments(
        Array.isArray(data)
          ? data
          : data.content || []
      );

    } catch (err) {

      setError(
        err.response?.data?.message ||
        "Unable to load documents."
      );

    } finally {

      setLoading(false);

    }
  }

  async function handleDelete(id) {

    if (
      !window.confirm(
        "Delete this document?"
      )
    ) {
      return;
    }

    try {

      await documentService.delete(id);

      await loadDocuments();

    } catch (err) {

      setError(
        "Unable to delete document."
      );

    }
  }

  if (loading) {

    return (
      <Loading
        message="Loading documents..."
      />
    );

  }

  return (
    <div>

      <div className="page-header">

        <div>

          <h1>
            Documents
          </h1>

          <p>
            Manage documents used by the
            AI RAG pipeline.
          </p>

        </div>

        <Link
          className="button"
          to="/documents/upload"
        >
          Upload Document
        </Link>

      </div>

      <ErrorMessage
        message={error}
      />

      <div className="card">

        {documents.length === 0 ? (

          <div className="empty">

            No documents found.

          </div>

        ) : (

          <table>

            <thead>

              <tr>

                <th>
                  Name
                </th>

                <th>
                  Status
                </th>

                <th>
                  Created
                </th>

                <th>
                  Actions
                </th>

              </tr>

            </thead>

            <tbody>

              {documents.map(
                (document) => (

                  <tr
                    key={
                      document.id
                    }
                  >

                    <td>
                      {
                        document.fileName ||
                        document.name
                      }
                    </td>

                    <td>
                      <span className="badge">
                        {
                          document.status ||
                          "UNKNOWN"
                        }
                      </span>
                    </td>

                    <td>
                      {
                        document.createdAt ||
                        "-"
                      }
                    </td>

                    <td>

                      <button
                        className="danger-button"
                        onClick={() =>
                          handleDelete(
                            document.id
                          )
                        }
                      >
                        Delete
                      </button>

                    </td>

                  </tr>

                )
              )}

            </tbody>

          </table>

        )}

      </div>

    </div>
  );
}

export default Documents;