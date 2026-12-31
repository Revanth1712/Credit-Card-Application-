
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { applicationSchema } from "../schemas/applicationSchema";
import "./ApplicationForm.css";

function ApplicationForm() {
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm({
    resolver: zodResolver(applicationSchema),
    defaultValues: {
      fullName: "",
      email: "",
      phone: "",
      employmentType: "",
      annualSalary: "",
      existingCreditCards: "0",
      documentType: "",
      documentNumber: "",
    },
  });

  const onSubmit = (data) => {
    console.log("Application Details:", data);
    alert("Form validated successfully!");
  };

  return (
    <div className="application-page">
      <div className="application-container">
        <div className="application-heading">
          <h1>Credit Card Application</h1>
          <p>Enter your details to get started with NOVA BANK.</p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)}>

          <section className="form-section">
            <h2>Personal Information</h2>

            <div className="form-group">
              <label>Full Name</label>
              <input
                type="text"
                placeholder="Enter your full name"
                {...register("fullName")}
              />
              <p className="error-message">{errors.fullName?.message}</p>
            </div>

            <div className="form-row">
              <div className="form-group">
                <label>Email Address</label>
                <input
                  type="email"
                  placeholder="Enter your email"
                  {...register("email")}
                />
                <p className="error-message">{errors.email?.message}</p>
              </div>

              <div className="form-group">
                <label>Phone Number</label>
                <input
                  type="tel"
                  placeholder="Enter your phone number"
                  {...register("phone")}
                />
                <p className="error-message">{errors.phone?.message}</p>
              </div>
            </div>
          </section>

          <section className="form-section">
            <h2>Employment Information</h2>

            <div className="form-group">
              <label>Employment Type</label>
              <select {...register("employmentType")}>
                <option value="">Select employment type</option>
                <option value="Salaried">Salaried</option>
                <option value="Self-Employed">Self-Employed</option>
                <option value="Business">Business</option>
                <option value="Other">Other</option>
              </select>
              <p className="error-message">
                {errors.employmentType?.message}
              </p>
            </div>

            <div className="form-row">
              <div className="form-group">
                <label>Annual Salary</label>
                <input
                  type="number"
                  min="1"
                  placeholder="Enter annual salary"
                  {...register("annualSalary", {
                    valueAsNumber: true,
                  })}
                />
                <p className="error-message">
                  {errors.annualSalary?.message}
                </p>
              </div>

              <div className="form-group">
                <label>Existing Credit Cards</label>
                <input
                  type="number"
                  min="0"
                  placeholder="Number of cards"
                  {...register("existingCreditCards", {
                    valueAsNumber: true,
                  })}
                />
                <p className="error-message">
                  {errors.existingCreditCards?.message}
                </p>
              </div>
            </div>
          </section>

          <section className="form-section">
            <h2>Identity Information</h2>

            <div className="form-group">
              <label>Identity Document Type</label>
              <select {...register("documentType")}>
                <option value="">Select document type</option>
                <option value="National ID">National ID</option>
                <option value="Passport">Passport</option>
                <option value="Other Government ID">
                  Other Government ID
                </option>
              </select>
              <p className="error-message">
                {errors.documentType?.message}
              </p>
            </div>

            <div className="form-group">
              <label>Identity Document Number</label>
              <input
                type="text"
                placeholder="Enter document number"
                {...register("documentNumber")}
              />
              <p className="error-message">
                {errors.documentNumber?.message}
              </p>
            </div>
          </section>

          <button
            type="submit"
            className="submit-application-btn"
            disabled={isSubmitting}
          >
            Submit Application
          </button>

        </form>
      </div>
    </div>
  );
}

export default ApplicationForm;
