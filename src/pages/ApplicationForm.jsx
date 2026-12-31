import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";

import { applicationSchema } from "../schemas/applicationSchema";
import api from "../services/api";

import "./ApplicationForm.css";

function ApplicationForm() {
  const [successMessage, setSuccessMessage] = useState("");
  const [errorMessage, setErrorMessage] = useState("");
  const [applicationId, setApplicationId] = useState("");

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    reset,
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

  const onSubmit = async (data) => {
    setSuccessMessage("");
    setErrorMessage("");
    setApplicationId("");

    try {
      const response = await api.post("/applications", data);

      const receivedApplicationId = response.data.applicationId;

      setApplicationId(receivedApplicationId || "");

      setSuccessMessage(
        receivedApplicationId
          ? "Your credit card application was submitted successfully!"
          : "Application submitted successfully!"
      );

      console.log("Application Response:", response.data);

      reset();
    } catch (error) {
      console.error("Application Submission Error:", error);

      const message =
        error.response?.data?.message ||
        error.response?.data?.detail ||
        error.response?.data?.error ||
        error.message ||
        "Unable to submit your application. Please try again.";

      setErrorMessage(message);
    }
  };

  return (
    <div className="application-page">
      <div className="application-container">
        <div className="application-heading">
          <h1>Credit Card Application</h1>
          <p>Enter your details to get started with NOVA BANK.</p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)}>
          {/* Personal Information */}
          <section className="form-section">
            <h2>Personal Information</h2>

            <div className="form-group">
              <label>Full Name</label>
              <input
                type="text"
                placeholder="Enter your full name"
                {...register("fullName")}
              />
              <p className="error-message">
                {errors.fullName?.message}
              </p>
            </div>

            <div className="form-row">
              <div className="form-group">
                <label>Email Address</label>
                <input
                  type="email"
                  placeholder="Enter your email"
                  {...register("email")}
                />
                <p className="error-message">
                  {errors.email?.message}
                </p>
              </div>

              <div className="form-group">
                <label>Phone Number</label>
                <input
                  type="tel"
                  placeholder="Enter your phone number"
                  {...register("phone")}
                />
                <p className="error-message">
                  {errors.phone?.message}
                </p>
              </div>
            </div>
          </section>

          {/* Employment Information */}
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
                  min="0.01"
                  step="0.01"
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
                  step="1"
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

          {/* Identity Information */}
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
                maxLength={30}
                {...register("documentNumber")}
              />
              <p className="error-message">
                {errors.documentNumber?.message}
              </p>
            </div>
          </section>

          {/* API Response Messages */}
          {successMessage && (
            <div className="success-message">
              <p>{successMessage}</p>

              {applicationId && (
                <p>
                  <strong>Application ID:</strong> {applicationId}
                </p>
              )}
            </div>
          )}

          {errorMessage && (
            <p className="error-message">{errorMessage}</p>
          )}

          {/* Submit Button */}
          <button
            type="submit"
            className="submit-application-btn"
            disabled={isSubmitting}
          >
            {isSubmitting ? "Submitting..." : "Submit Application"}
          </button>
        </form>
      </div>
    </div>
  );
}

export default ApplicationForm;
