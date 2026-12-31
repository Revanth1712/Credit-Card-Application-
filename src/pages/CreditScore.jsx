
import "./CreditScore.css";

function CreditScore() {
  // Temporary display data.
  // Actual score will come from the backend API.
  const score = 500;

  const getEligibility = (creditScore) => {
    switch (creditScore) {
      case 500:
        return {
          card: "Platinum Card",
          limit: "$40,000",
          message: "You are eligible for a Platinum Card.",
        };

      case 300:
        return {
          card: "Gold Card",
          limit: "$20,000",
          message: "You are eligible for a Gold Card.",
        };

      case 150:
        return {
          card: "Visa Card",
          limit: "$10,000",
          message: "You are eligible for a Visa Card.",
        };

      case 50:
        return {
          card: "Additional Documents Required",
          limit: "Not available",
          message: "Please submit additional documents for review.",
        };

      default:
        return {
          card: "Not determined",
          limit: "Not available",
          message: "Your eligibility could not be determined.",
        };
    }
  };

  const eligibility = getEligibility(score);

  return (
    <div className="credit-score-page">
      <div className="credit-score-container">
        <div className="credit-score-heading">
          <h1>Your Credit Score</h1>
          <p>Understand your credit rating and card eligibility.</p>
        </div>

        <div className="score-card">
          <p className="score-label">Your Current Credit Score</p>

          <h2 className="score-value">{score}</h2>

          <p className="score-description">
            Your score determines your credit card eligibility.
          </p>
        </div>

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

        <div className="score-note">
          {eligibility.message}
        </div>
      </div>
    </div>
  );
}

export default CreditScore;
