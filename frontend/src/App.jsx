import {
  Routes,
  Route
} from "react-router-dom";

import Layout from "./components/Layout";

import Dashboard from "./pages/Dashboard";
import Documents from "./pages/Documents";
import UploadDocument from "./pages/UploadDocument";
import RagChat from "./pages/RagChat";
import Health from "./pages/Health";

function App() {

  return (
    <Routes>

      <Route
        path="/"
        element={<Layout />}
      >

        <Route
          index
          element={<Dashboard />}
        />

        <Route
          path="documents"
          element={<Documents />}
        />

        <Route
          path="documents/upload"
          element={<UploadDocument />}
        />

        <Route
          path="rag"
          element={<RagChat />}
        />

        <Route
          path="health"
          element={<Health />}
        />

      </Route>

    </Routes>
  );
}

export default App;