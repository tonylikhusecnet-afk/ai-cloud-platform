import {
  NavLink
} from "react-router-dom";

function Sidebar() {

  const links = [
    {
      path: "/",
      label: "Dashboard"
    },
    {
      path: "/documents",
      label: "Documents"
    },
    {
      path: "/documents/upload",
      label: "Upload Document"
    },
    {
      path: "/rag",
      label: "AI RAG Chat"
    },
    {
      path: "/health",
      label: "System Health"
    }
  ];

  return (
    <aside className="sidebar">

      <nav>

        {links.map((link) => (

          <NavLink
            key={link.path}
            to={link.path}
            className={({ isActive }) =>
              isActive
                ? "nav-link active"
                : "nav-link"
            }
          >
            {link.label}
          </NavLink>

        ))}

      </nav>

    </aside>
  );
}

export default Sidebar;