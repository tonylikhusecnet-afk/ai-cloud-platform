import {
  useEffect,
  useState
} from "react";

import api from "../services/api";

function Health() {

  const [
    health,
    setHealth
  ] = useState(null);

  const [
    loading,
    setLoading
  ] = useState(true);

  useEffect(() => {

    checkHealth();

  }, []);

  async function checkHealth() {

    try {

      const response =
        await api.get(
          "/actuator/health"
        );

      setHealth(
        response.data
      );

    } catch (error) {

      setHealth({
        status: "DOWN"
      });

    } finally {

      setLoading(false);

    }
  }

  return (
    <div>

      <div className="page-header">

        <div>

          <h1>
            System Health
          </h1>

          <p>
            Spring Boot Actuator health
            information.
          </p>

        </div>

      </div>

      <div className="card">

        {loading ? (

          <p>
            Checking system health...
          </p>

        ) : (

          <>

            <h2>
              Status
            </h2>

            <div
              className={
                health?.status === "UP"
                  ? "health-up"
                  : "health-down"
              }
            >
              {health?.status}
            </div>

            {health?.components && (

              <div className="health-grid">

                {Object.entries(
                  health.components
                ).map(
                  ([name, component]) => (

                    <div
                      className="health-item"
                      key={name}
                    >

                      <strong>
                        {name}
                      </strong>

                      <span>
                        {component.status}
                      </span>

                    </div>

                  )
                )}

              </div>

            )}

          </>

        )}

      </div>

    </div>
  );
}

export default Health;