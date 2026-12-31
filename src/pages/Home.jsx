
import '../App.css'

function App() {
  return (
    <div className="website">

      {/* Navigation */}
      <nav className="navbar">
        <a href="/" className="brand">
          <span className="brand-icon">N</span>
          <span>NOVA<span className="brand-light">BANK</span></span>
        </a>

        <div className="nav-links">
          <a href="#home">Home</a>
          <a href="#benefits">Benefits</a>
          <a href="#cards">Our Cards</a>
          <a href="#process">How it works</a>
        </div>

        <a href="#apply" className="nav-button">
          Apply Now <span>↗</span>
        </a>
      </nav>

      {/* Hero Section */}
      <main>
        <section className="hero-section" id="home">
          <div className="hero-content">
            <div className="eyebrow">
              <span className="live-dot"></span>
              BANKING MADE BETTER
            </div>

            <h1>
              Your next chapter
              <br />
              starts with <span>credit.</span>
            </h1>

            <p className="hero-description">
              Discover a smarter way to spend, save and grow.
              Find the credit card that matches your lifestyle
              with a simple and seamless application process.
            </p>

            <div className="hero-actions">
              <a href="#apply" className="primary-button">
                Get Your Card <span>→</span>
              </a>
              <a href="#process" className="secondary-button">
                Explore benefits
              </a>
            </div>

            <div className="hero-trust">
              <div className="trust-item">
                <strong>Simple</strong>
                <span>Application</span>
              </div>
              <div className="trust-divider"></div>
              <div className="trust-item">
                <strong>Smart</strong>
                <span>Credit assessment</span>
              </div>
              <div className="trust-divider"></div>
              <div className="trust-item">
                <strong>Secure</strong>
                <span>PIN management</span>
              </div>
            </div>
          </div>

          <div className="hero-visual">
            <div className="visual-circle"></div>

            <div className="floating-label label-top">
              <span>✦</span> Designed for you
            </div>

            <div className="credit-card">
              <div className="card-top">
                <span>NOVA BANK</span>
                <span className="card-chip">▦</span>
              </div>

              <div className="card-number">
                •••• &nbsp; •••• &nbsp; •••• &nbsp; 4829
              </div>

              <div className="card-bottom">
                <div>
                  <small>CARD HOLDER</small>
                  <p>YOUR NAME</p>
                </div>
                <div className="card-network">VISA</div>
              </div>
            </div>

            <div className="floating-label label-bottom">
              <span>✓</span> Your financial journey
            </div>
          </div>
        </section>

        {/* Benefits */}
        <section className="benefits-section" id="benefits">
          <div className="section-heading">
            <span className="section-tag">WHY NOVA BANK</span>
            <h2>More than just a credit card.</h2>
            <p>Experience banking designed around your needs.</p>
          </div>

          <div className="benefit-grid">
            <article className="benefit-card">
              <div className="benefit-icon">✦</div>
              <h3>Easy Application</h3>
              <p>Apply online with a simple process and minimal information.</p>
            </article>

            <article className="benefit-card">
              <div className="benefit-icon">◈</div>
              <h3>Smart Assessment</h3>
              <p>Get your application assessed based on your credit profile.</p>
            </article>

            <article className="benefit-card">
              <div className="benefit-icon">⌑</div>
              <h3>Secure Banking</h3>
              <p>Manage your card and securely set up your first-time PIN.</p>
            </article>
          </div>
        </section>

        {/* Card types */}
        <section className="cards-section" id="cards">
          <div className="section-heading">
            <span className="section-tag">EXPLORE YOUR OPTIONS</span>
            <h2>Find your kind of card.</h2>
            <p>Explore the available card categories.</p>
          </div>

          <div className="card-options">
            <div className="option-card platinum">
              <span>01 / PREMIUM</span>
              <h3>Platinum</h3>
              <p>For customers eligible for premium credit benefits.</p>
              <strong>$40,000</strong>
              <small>Credit limit</small>
            </div>

            <div className="option-card gold">
              <span>02 / CLASSIC</span>
              <h3>Gold</h3>
              <p>A credit option for your everyday financial needs.</p>
              <strong>$20,000</strong>
              <small>Credit limit</small>
            </div>

            <div className="option-card visa">
              <span>03 / ESSENTIAL</span>
              <h3>Visa</h3>
              <p>A convenient credit option for eligible customers.</p>
              <strong>$10,000</strong>
              <small>Credit limit</small>
            </div>
          </div>
          <p className="disclaimer">
            Card type and credit limit are subject to credit assessment
            and application approval.
          </p>
        </section>

        {/* Application process */}
        <section className="process-section" id="process">
          <div className="section-heading">
            <span className="section-tag">GETTING STARTED</span>
            <h2>Your journey, made simple.</h2>
            <p>Four simple stages to get started.</p>
          </div>

          <div className="process-grid">
            <div className="process-item">
              <span>01</span>
              <h3>Apply</h3>
              <p>Submit your personal, employment and identity details.</p>
            </div>
            <div className="process-item">
              <span>02</span>
              <h3>Assessment</h3>
              <p>Your credit information is evaluated.</p>
            </div>
            <div className="process-item">
              <span>03</span>
              <h3>Approval</h3>
              <p>Receive an approval decision and card details if eligible.</p>
            </div>
            <div className="process-item">
              <span>04</span>
              <h3>Activate</h3>
              <p>Complete your first-time PIN setup securely.</p>
            </div>
          </div>
        </section>

        {/* CTA */}
        <section className="cta-section" id="apply">
          <div>
            <span className="section-tag">YOUR NEXT STEP</span>
            <h2>Ready to get started?</h2>
            <p>Take the first step towards a smarter credit experience.</p>
          </div>
          <a href="/apply" className="primary-button">
            Start Application →
          </a>
        </section>
      </main>

      {/* Footer */}
      <footer className="footer">
        <a href="/" className="brand">
          <span className="brand-icon">N</span>
          NOVA BANK
        </a>
        <p>Smarter banking. Better possibilities.</p>
        <span>© 2026 Nova Bank. Hackathon demonstration project.</span>
      </footer>

    </div>
  )
}

export default App
