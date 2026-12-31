
import { useEffect, useState } from "react";
import api from "../services/api";
import "./CreditScore.css";

function CreditScore() {
  const [score, setScore] = useState(null);
  const [application, setApplication] = useState(null);
  const [message, setMessage] = useState("");
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const fetchCreditScore = async () => {
      const customerId = sessionStorage.getItem("creditCustomerId");

      const savedApplication = sessionStorage.getItem("creditApplication");

      if (savedApplication) {
        try {
          setApplication(JSON.parse(savedApplication));
        } catch {
          setApplication(null);
        }
      }

      if (!customerId) {
        setMessage(
          "Please check your application status first to retrieve your credit score."
        );
        setIsLoading(false);
        return;
      }

      try {
        const response = await api.get(
          `/credit-scores/${encodeURIComponent(customerId)}`
        );

        setScore(response.data.creditScore);
      } catch (error) {
        console.error("Credit score error:", error);

        if (error.response?.status === 404) {
          setMessage(
            "Your credit score is not available yet. Please try again later."
          );
        } else {
          setMessage(
            error.response?.data?.message ||
            "Unable to retrieve your credit score. Please try again."
          );
        }
      } finally {
        setIsLoading(false);
      }
    };

    fetchCreditScore();
  }, []);

  const formatCreditLimit = (limit) => {
    if (limit === null || limit === undefined) {
      return "Not available";
    }

    return new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      maximumFractionDigits: 2,
    }).format(limit);
  };

  const eligibility = {
    card: application?.cardType || "Not assigned",
    limit: formatCreditLimit(application?.creditLimit),
    message: application?.status
      ? `Your application status is ${application.status}.`
      : "Your card eligibility details are not available yet.",
  };

  return (
    <div className="credit-score-page">
      <div className="credit-score-container">
        <div className="credit-score-heading">
          <h1>Your Credit Score</h1>
          <p>Understand your credit rating and card eligibility.</p>
        </div>

        <div className="score-card">
          <p className="score-label">Your Current Credit Score</p>

          <h2 className="score-value">
            {isLoading ? "Loading..." : score ?? "--"}
          </h2>

          <p className="score-description">
            Your score determines your credit card eligibility.
          </p>
        </div>

        {message && (
          <div className="score-note" role="alert">
            {message}
          </div>
        )}

        <div className="eligibility-card">
          <h2>Credit Card Eligibility</h2>

          <div className="eligibility-details">
            <div className="eligibility-item">
              <p>Eligible Card</p>
              <h3>{eligibility.card}</h3>
            </div>

            <div className="eligibility-item">
              <p>Credit Limit</p>
              <h3>{eligibility.limit}</h3>
            </div>
          </div>
        </div>

        {!message && !isLoading && (
          <div className="score-note">
            {eligibility.message}
          </div>
        )}
      </div>
    </div>
  );
}

export default CreditScore;
