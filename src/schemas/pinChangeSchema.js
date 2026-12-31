
import { z } from "zod";

export const pinChangeSchema = z
  .object({
    applicationId: z
      .string()
      .trim()
      .min(1, "Application ID is required"),

    cardNumber: z
      .string()
      .trim()
      .min(12, "Please enter a valid card number"),

    firstTimePin: z
      .string()
      .regex(/^\d{4}$/, "Temporary PIN must contain exactly 4 digits"),

    documentId: z
      .string()
      .trim()
      .min(4, "Please enter a valid identity document ID"),

    newPin: z
      .string()
      .regex(/^\d{4}$/, "New PIN must contain exactly 4 digits"),

    confirmPin: z
      .string()
      .regex(/^\d{4}$/, "Confirm PIN must contain exactly 4 digits"),
  })
  .refine((data) => data.newPin === data.confirmPin, {
    message: "PINs do not match",
    path: ["confirmPin"],
  })
  .refine((data) => data.newPin !== data.firstTimePin, {
    message: "New PIN must be different from the first-time PIN",
    path: ["newPin"],
  });
