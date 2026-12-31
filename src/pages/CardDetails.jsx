
import "./CardDetails.css";

function CardDetails() {
  // Temporary display data.
  // Actual card details will come from the backend.
  const card = {
    holderName: "JOHN DOE",
    cardNumber: "**** **** **** 4567",
    cardType: "PLATINUM",
    creditLimit: "$40,000",
    expiryDate: "12/30",
    status: "Approved",
  };

  return (
    <div className="card-details-page">
      <div className="card-details-container">
        <div className="card-details-heading">
          <h1>Your Credit Card</h1>
          <p>View your approved credit card details.</p>
        </div>

        <div className="bank-card">
          <div className="bank-card-top">
            <span className="bank-card-brand">NOVA BANK</span>
            <div className="bank-card-chip"></div>
          </div>

          <div className="bank-card-number">
            {card.cardNumber}
          </div>

          <div className="bank-card-bottom">
            <div>
              <p className="bank-card-label">CARDHOLDER</p>
              <p className="bank-card-value">{card.holderName}</p>
            </div>

            <div>
              <p className="bank-card-label">EXPIRES</p>
              <p className="bank-card-value">{card.expiryDate}</p>
            </div>

            <div>
              <p className="bank-card-label">CARD TYPE</p>
              <p className="bank-card-value">{card.cardType}</p>
            </div>
          </div>
        </div>

        <div className="card-info">
          <h2>Card Information</h2>

          <div className="card-info-grid">
            <div className="card-info-item">
              <p>Cardholder Name</p>
              <h3>{card.holderName}</h3>
            </div>

            <div className="card-info-item">
              <p>Card Type</p>
              <h3>{card.cardType}</h3>
            </div>

            <div className="card-info-item">
              <p>Credit Limit</p>
              <h3>{card.creditLimit}</h3>
            </div>

            <div className="card-info-item">
              <p>Expiry Date</p>
              <h3>{card.expiryDate}</h3>
            </div>

            <div className="card-info-item">
              <p>Application Status</p>
              <h3>{card.status}</h3>
            </div>
          </div>

          <div className="card-approval-message">
            Your credit card application has been approved!
          </div>
        </div>
      </div>
    </div>
  );
}

export default CardDetails;
