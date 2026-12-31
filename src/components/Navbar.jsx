import { Link, NavLink } from "react-router-dom";
import { useState } from "react";
import { Menu, X } from "lucide-react";
import "./Navbar.css";

function Navbar() {
  const [menuOpen, setMenuOpen] = useState(false);

  const closeMenu = () => setMenuOpen(false);

  return (
    <nav className="navbar">
      <Link to="/" className="navbar-logo" onClick={closeMenu}>
        NOVA <span>BANK</span>
      </Link>

      <button
        className="navbar-toggle"
        onClick={() => setMenuOpen(!menuOpen)}
        aria-label="Toggle navigation"
      >
        {menuOpen ? <X size={24} /> : <Menu size={24} />}
      </button>

      <div className={`navbar-links ${menuOpen ? "active" : ""}`}>
        <NavLink to="/" onClick={closeMenu}>Home</NavLink>
        <NavLink to="/apply" onClick={closeMenu}>Apply</NavLink>
        <NavLink to="/status" onClick={closeMenu}>Application Status</NavLink>
        <NavLink to="/credit-score" onClick={closeMenu}>Credit Score</NavLink>
        <NavLink to="/card-details" onClick={closeMenu}>Card Details</NavLink>
        <NavLink to="/pin-change" onClick={closeMenu}>Set PIN</NavLink>
      </div>
    </nav>
  );
}

export default Navbar;