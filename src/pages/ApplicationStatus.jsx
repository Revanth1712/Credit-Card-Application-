
import { useState } from "react";
import api from "../services/api";
import "./ApplicationStatus.css";

function ApplicationStatus() {
  const [applicationId, setApplicationId] = useState("");
  const [application, setApplication] = useState(null);
  const [message, setMessage] = useState("");
  const [isLoading, setIsLoading] = useState(false);

  const handleSubmit = async (event) => {
    event.preventDefault();

    const id = applicationId.trim();

    if (!id) {
      setMessage("Please enter your application ID.");
      setApplication(null);
      return;
    }

    setIsLoading(true);
    setMessage("");
    setApplication(null);

    sessionStorage.removeItem("creditCustomerId");

    try {
      const response = await api.get(
        `/applications/${encodeURIComponent(id)}`
      );

      setApplication(response.data);

      if (response.data.customerId) {
        sessionStorage.setItem(
          "creditCustomerId",
          response.data.customerId
        );
      }
    } catch (error) {
      console.error("Application status error:", error);

      if (error.response?.status === 404) {
        setMessage("No application found with this Application ID.");
      } else {
        setMessage(
          error.response?.data?.message ||
          "Unable to fetch application status. Please try again."
        );
      }
    } finally {
      setIsLoading(false);
    }
  };

  const formatCreditLimit = (limit) => {
    if (limit === null || limit === undefined) return "Not available";

    return new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 2,
    }).format(limit);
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
              setApplication(null);
              sessionStorage.removeItem("creditCustomerId");
            }}
          />

          <button type="submit" disabled={isLoading}>
            {isLoading ? "Checking..." : "Check Status"}
          </button>
        </form>

        {isLoading && (
          <div className="status-message" role="status">
            Fetching your application details...
          </div>
        )}

        {message && (
          <div className="status-message" role="alert">
            {message}
          </div>
        )}

        {application && (
          <div className="application-result">
            <h2>Application Details</h2>

            <div className="application-result-item">
              <strong>Application ID:</strong>
              <span>{application.applicationId}</span>
            </div>

            <div className="application-result-item">
              <strong>Application Status:</strong>
              <span className="application-status-value">
                {application.status}
              </span>
            </div>

            <div className="application-result-item">
              <strong>Credit Score:</strong>
              <span>
                {application.creditScore ?? "Not available"}
              </span>
            </div>

            <div className="application-result-item">
              <strong>Card Type:</strong>
              <span>{application.cardType || "Not assigned"}</span>
            </div>

            <div className="application-result-item">
              <strong>Credit Limit:</strong>
              <span>{formatCreditLimit(application.creditLimit)}</span>
            </div>

            <div className="application-result-item">
              <strong>Submitted At:</strong>
              <span>
                {application.submittedAt
                  ? new Date(application.submittedAt).toLocaleString("en-IN")
                  : "Not available"}
              </span>
            </div>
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
