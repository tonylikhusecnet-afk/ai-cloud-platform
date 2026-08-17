import {
  Link
} from "react-router-dom";

function Dashboard() {

  return (
    <div>

      <div className="page-header">

        <div>

          <h1>
            AI Cloud Platform
          </h1>

          <p>
            Spring Boot + AI + Kafka +
            PostgreSQL + Redis + Kubernetes
          </p>

        </div>

      </div>

      <div className="dashboard-grid">

        <div className="card">

          <h3>
            Documents
          </h3>

          <div className="metric">
            --
          </div>

          <Link to="/documents">
            View Documents
          </Link>

        </div>

        <div className="card">

          <h3>
            RAG
          </h3>

          <div className="metric">
            AI
          </div>

          <Link to="/rag">
            Ask AI
          </Link>

        </div>

        <div className="card">

          <h3>
            PostgreSQL
          </h3>

          <div className="metric healthy">
            Connected
          </div>

        </div>

        <div className="card">

          <h3>
            Kafka
          </h3>

          <div className="metric healthy">
            Running
          </div>

        </div>

      </div>

      <div className="architecture-card">

        <h2>
          AI Processing Pipeline
        </h2>

        <div className="pipeline">

          <div>
            Upload
          </div>

          <span>→</span>

          <div>
            OCR
          </div>

          <span>→</span>

          <div>
            Chunking
          </div>

          <span>→</span>

          <div>
            Embedding
          </div>

          <span>→</span>

          <div>
            Vector DB
          </div>

          <span>→</span>

          <div>
            RAG
          </div>

          <span>→</span>

          <div>
            LLM
          </div>

        </div>

      </div>

    </div>
  );
}

export default Dashboard;