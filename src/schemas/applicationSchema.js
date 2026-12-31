
import { z } from "zod";

export const applicationSchema = z.object({
  fullName: z
    .string()
    .trim()
    .min(3, "Name must contain at least 3 characters")
    .max(100, "Name is too long"),

  email: z
    .string()
    .trim()
    .email("Enter a valid email address")
    .max(255, "Email is too long")
    .transform((value) => value.toLowerCase()),

  phone: z
    .string()
    .regex(/^\+?[0-9]{10,15}$/, "Enter a valid phone number"),

  employmentType: z
    .string()
    .min(1, "Please select your employment type"),

  annualSalary: z
    .number()
    .positive("Annual salary must be greater than zero")
    .max(9999999999999.99, "Annual salary is too large")
    .refine(
      (value) => Number(value.toFixed(2)) === value,
      "Annual salary can have at most 2 decimal places"
    ),

  existingCreditCards: z
    .number()
    .int("Enter a whole number")
    .min(0, "Credit card count cannot be negative"),

  documentType: z
    .string()
    .min(1, "Please select an identity document type"),

  documentNumber: z
    .string()
    .trim()
    .transform((value) => value.toUpperCase())
    .pipe(
      z.string().regex(
        /^[A-Z0-9-]{4,30}$/,
        "Document number must contain 4 to 30 letters, digits or hyphens"
      )
    ),
});
