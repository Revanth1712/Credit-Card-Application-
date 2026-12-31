import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { LockKeyhole, ShieldCheck } from "lucide-react";

import { pinChangeSchema } from "../schemas/pinChangeSchema";
import "./PinChange.css";

function PinChange() {
  const [message, setMessage] = useState("");

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
    reset,
  } = useForm({
    resolver: zodResolver(pinChangeSchema),
    defaultValues: {
      cardNumber: "",
      firstTimePin: "",
      documentId: "",
      newPin: "",
      confirmPin: "",
    },
  });

  const onSubmit = () => {
    setMessage(
      "Your details have been validated. PIN update will be available after backend integration."
    );

    reset();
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
              maxLength={6}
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
              maxLength={6}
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
              maxLength={6}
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
            Set New PIN
          </button>

          {message && (
            <p className="pin-success">{message}</p>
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