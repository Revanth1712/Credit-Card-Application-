import { Link } from "react-router-dom";
import { CreditCard, ShieldCheck } from "lucide-react";
import "./Footer.css";

function Footer() {
  return (
    <footer className="footer">
      <div className="footer-content">
        <div className="footer-brand">
          <h2>NOVA <span>BANK</span></h2>
          <p>Banking made simple, secure and accessible.</p>
        </div>

        <div className="footer-links">
          <h3>Quick Links</h3>
          <Link to="/">Home</Link>
          <Link to="/apply">Apply for a Card</Link>
          <Link to="/status">Application Status</Link>
          <Link to="/card-details">Card Details</Link>
        </div>

        <div className="footer-security">
          <h3>Bank with Confidence</h3>
          <p><ShieldCheck size={17} /> Secure banking experience</p>
          <p><CreditCard size={17} /> Simple card management</p>
        </div>
      </div>

      <div className="footer-bottom">
        <p>© {new Date().getFullYear()} NOVA BANK. All rights reserved.</p>
      </div>
    </footer>
  );
}

export default Footer;