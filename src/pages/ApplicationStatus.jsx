
import { useState } from "react";
import "./ApplicationStatus.css";

function ApplicationStatus() {
  const [applicationId, setApplicationId] = useState("");
  const [message, setMessage] = useState("");

  const handleSubmit = (event) => {
    event.preventDefault();

    if (!applicationId.trim()) {
      setMessage("Please enter your application ID.");
      return;
    }

    setMessage(
      "Status lookup will be available once the backend API is connected."
    );
  };

  return (
    <div className="status-page">
      <div className="status-container">
        <div className="status-heading">
          <h1>Track Your Application</h1>
          <p>
            Enter your application ID to check the progress
            of your credit card application.
          </p>
        </div>

        <form
          className="status-search-form"
          onSubmit={handleSubmit}
        >
          <input
            type="text"
            placeholder="Enter Application ID"
            value={applicationId}
            onChange={(event) => {
              setApplicationId(event.target.value);
              setMessage("");
            }}
          />

          <button type="submit">
            Check Status
          </button>
        </form>

        {message && (
          <div className="status-message" role="status">
            {message}
          </div>
        )}

        <div className="status-guide">
          <h2>Understanding Application Status</h2>

          <div className="status-guide-item">
            <span className="status-dot pending-dot"></span>
            <span>
              <strong>Pending:</strong> Your application is being reviewed.
            </span>
          </div>

          <div className="status-guide-item">
            <span className="status-dot approved-dot"></span>
            <span>
              <strong>Approved:</strong> Your application has been approved.
            </span>
          </div>

          <div className="status-guide-item">
            <span className="status-dot rejected-dot"></span>
            <span>
              <strong>Rejected:</strong> Your application was not approved.
            </span>
          </div>

          <div className="status-guide-item">
            <span className="status-dot documents-dot"></span>
            <span>
              <strong>Additional Documents:</strong> More documents are required.
            </span>
          </div>
        </div>
      </div>
    </div>
  );
}

export default ApplicationStatus;
