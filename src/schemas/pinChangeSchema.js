import { z } from "zod";

export const pinChangeSchema = z
  .object({
    cardNumber: z
      .string()
      .trim()
      .min(12, "Please enter a valid card number"),

    firstTimePin: z
      .string()
      .regex(/^\d{4,6}$/, "PIN must contain 4 to 6 digits"),

    documentId: z
      .string()
      .trim()
      .min(4, "Please enter a valid identity document ID"),

    newPin: z
      .string()
      .regex(/^\d{4,6}$/, "New PIN must contain 4 to 6 digits"),

    confirmPin: z
      .string()
      .regex(/^\d{4,6}$/, "Confirm PIN must contain 4 to 6 digits"),
  })
  .refine((data) => data.newPin === data.confirmPin, {
    message: "PINs do not match",
    path: ["confirmPin"],
  })
  .refine((data) => data.newPin !== data.firstTimePin, {
    message: "New PIN must be different from the first-time PIN",
    path: ["newPin"],
  });