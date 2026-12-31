
import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { LockKeyhole, ShieldCheck } from "lucide-react";

import api from "../services/api";
import { pinChangeSchema } from "../schemas/pinChangeSchema";
import "./PinChange.css";

function PinChange() {
  const [message, setMessage] = useState("");
  const [isSuccess, setIsSuccess] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    reset,
  } = useForm({
    resolver: zodResolver(pinChangeSchema),
    defaultValues: {
      applicationId: "",
      cardNumber: "",
      firstTimePin: "",
      documentId: "",
      newPin: "",
      confirmPin: "",
    },
  });

  const onSubmit = async (data) => {
    setMessage("");
    setIsSuccess(false);

    const payload = {
      applicationId: data.applicationId,
      cardNumber: data.cardNumber,
      identityDocumentId: data.documentId,
      tempPin: data.firstTimePin,
      newPin: data.newPin,
      confirmPin: data.confirmPin,
    };

    try {
      const response = await api.post("/pins/setup", payload);

      setIsSuccess(true);
      setMessage(
        response.data.message || "Your PIN has been set successfully."
      );

      reset({
        applicationId: data.applicationId,
        cardNumber: data.cardNumber,
        firstTimePin: "",
        documentId: data.documentId,
        newPin: "",
        confirmPin: "",
      });
    } catch (error) {
      setIsSuccess(false);

      setMessage(
        error.response?.data?.message ||
        error.response?.data?.error ||
        "Unable to set your PIN. Please check your details and try again."
      );
    }
  };

  return (
    <div className="pin-page">
      <div className="pin-container">
        <div className="pin-heading">
          <div className="pin-icon">
            <LockKeyhole size={30} />
          </div>

          <h1>Set Your New PIN</h1>

          <p>
            Verify your card details and identity to set your personal PIN.
          </p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="pin-form">

          <div className="pin-field">
            <label>Application ID</label>
            <input
              type="text"
              placeholder="Enter your application ID"
              {...register("applicationId")}
            />
            {errors.applicationId && (
              <span className="pin-error">
                {errors.applicationId.message}
              </span>
            )}
          </div>

          <div className="pin-field">
            <label>Card Number</label>
            <input
              type="text"
              placeholder="Enter your card number"
              {...register("cardNumber")}
            />
            {errors.cardNumber && (
              <span className="pin-error">
                {errors.cardNumber.message}
              </span>
            )}
          </div>

          <div className="pin-field">
            <label>First-Time PIN</label>
            <input
              type="password"
              inputMode="numeric"
              maxLength={4}
              placeholder="Enter first-time PIN"
              {...register("firstTimePin")}
            />
            {errors.firstTimePin && (
              <span className="pin-error">
                {errors.firstTimePin.message}
              </span>
            )}
          </div>

          <div className="pin-field">
            <label>Identity Document ID</label>
            <input
              type="text"
              placeholder="Enter your document ID"
              {...register("documentId")}
            />
            {errors.documentId && (
              <span className="pin-error">
                {errors.documentId.message}
              </span>
            )}
          </div>

          <div className="pin-field">
            <label>New PIN</label>
            <input
              type="password"
              inputMode="numeric"
              maxLength={4}
              placeholder="Create a new PIN"
              {...register("newPin")}
            />
            {errors.newPin && (
              <span className="pin-error">
                {errors.newPin.message}
              </span>
            )}
          </div>

          <div className="pin-field">
            <label>Confirm New PIN</label>
            <input
              type="password"
              inputMode="numeric"
              maxLength={4}
              placeholder="Confirm your new PIN"
              {...register("confirmPin")}
            />
            {errors.confirmPin && (
              <span className="pin-error">
                {errors.confirmPin.message}
              </span>
            )}
          </div>

          <button
            type="submit"
            className="pin-submit"
            disabled={isSubmitting}
          >
            <ShieldCheck size={18} />
            {isSubmitting ? "Setting PIN..." : "Set New PIN"}
          </button>

          {message && (
            <p className={isSuccess ? "pin-success" : "pin-error"}>
              {message}
            </p>
          )}
        </form>

        <p className="pin-security">
          <LockKeyhole size={14} />
          Your PIN should remain private and confidential.
        </p>
      </div>
    </div>
  );
}

export default PinChange;
