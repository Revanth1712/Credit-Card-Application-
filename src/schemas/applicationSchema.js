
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
    .email("Enter a valid email address"),

  phone: z
    .string()
    .regex(/^\+?[0-9]{10,15}$/, "Enter a valid phone number"),

  employmentType: z
    .string()
    .min(1, "Please select your employment type"),

  annualSalary: z
    .number()
    .positive("Annual salary must be greater than zero"),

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
    .min(4, "Enter a valid document number")
    .max(30, "Document number is too long"),
});
