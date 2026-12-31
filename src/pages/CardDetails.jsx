
import { useEffect, useState } from "react";
import api from "../services/api";
import "./CardDetails.css";

function CardDetails() {
  const [card, setCard] = useState(null);
  const [holderName, setHolderName] = useState("CUSTOMER");
  const [message, setMessage] = useState("");
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const fetchCardDetails = async () => {
      const savedApplication = sessionStorage.getItem("creditApplication");

      if (!savedApplication) {
        setMessage(
          "Please check your application status first to view your card details."
        );
        setIsLoading(false);
        return;
      }

      let application;

      try {
        application = JSON.parse(savedApplication);
      } catch {
        setMessage("Unable to read your application details.");
        setIsLoading(false);
        return;
      }

      if (!application.applicationId) {
        setMessage("Application ID is not available.");
        setIsLoading(false);
        return;
      }

      setHolderName(application.fullName?.toUpperCase() || "CUSTOMER");

      try {
        const response = await api.get(
          `/cards/${encodeURIComponent(application.applicationId)}`
        );

        setCard(response.data);
      } catch (error) {
        console.error("Card details error:", error);

        if (error.response?.status === 404) {
          setMessage(
            "Your card has not been generated yet. Please try again later."
          );
        } else {
          setMessage(
            error.response?.data?.message ||
              "Unable to retrieve card details. Please try again."
          );
        }
      } finally {
        setIsLoading(false);
      }
    };

    fetchCardDetails();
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

  const maskedCardNumber = (number) => {
    if (!number) return "Card number unavailable";

    if (number.includes("*")) return number;

    return `**** **** **** ${number.slice(-4)}`;
  };

  const expiryDate = "Not available";

  return (
    <div className="card-details-page">
      <div className="card-details-container">
        <div className="card-details-heading">
          <h1>Your Credit Card</h1>
          <p>View your approved credit card details.</p>
        </div>

        {isLoading && (
          <div className="card-approval-message">
            Loading your card details...
          </div>
        )}

        {message && (
          <div className="card-approval-message" role="alert">
            {message}
          </div>
        )}

        {card && (
          <>
            <div className="bank-card">
              <div className="bank-card-top">
                <span className="bank-card-brand">NOVA BANK</span>
                <div className="bank-card-chip"></div>
              </div>

              <div className="bank-card-number">
                {maskedCardNumber(card.cardNumber)}
              </div>

              <div className="bank-card-bottom">
                <div>
                  <p className="bank-card-label">CARDHOLDER</p>
                  <p className="bank-card-value">{holderName}</p>
                </div>

                <div>
                  <p className="bank-card-label">EXPIRES</p>
                  <p className="bank-card-value">{expiryDate}</p>
                </div>

                <div>
                  <p className="bank-card-label">CARD TYPE</p>
                  <p className="bank-card-value">
                    {card.cardType || "Not available"}
                  </p>
                </div>
              </div>
            </div>

            <div className="card-info">
              <h2>Card Information</h2>

              <div className="card-info-grid">
                <div className="card-info-item">
                  <p>Cardholder Name</p>
                  <h3>{holderName}</h3>
                </div>

                <div className="card-info-item">
                  <p>Card Type</p>
                  <h3>{card.cardType || "Not available"}</h3>
                </div>

                <div className="card-info-item">
                  <p>Credit Limit</p>
                  <h3>{formatCreditLimit(card.creditLimit)}</h3>
                </div>

                <div className="card-info-item">
                  <p>Expiry Date</p>
                  <h3>{expiryDate}</h3>
                </div>

                <div className="card-info-item">
                  <p>Application Status</p>
                  <h3>{card.status || "Not available"}</h3>
                </div>
              </div>

              <div className="card-approval-message">
                {card.status?.toLowerCase() === "approved"
                  ? "Your credit card application has been approved!"
                  : `Your card status is ${card.status || "currently unavailable"}.`}
              </div>
            </div>
          </>
        )}
      </div>
    </div>
  );
}

export default CardDetails;
