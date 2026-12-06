import { z } from 'zod'

export const transactionSchema = z.object({
  title: z.string().trim().min(2, 'Add a short description'),
  type: z.enum(['EXPENSE', 'INCOME', 'TRANSFER', 'REFUND', 'INVESTMENT', 'LOAN_PAYMENT']),
  amount: z.string().trim()
    .regex(/^(?:0|[1-9]\d{0,15})(?:\.\d{1,2})?$/, 'Enter an amount with at most two decimal places')
    .refine(value => /[1-9]/.test(value), 'Enter an amount greater than zero'),
  accountId: z.string().uuid('Choose an account'),
  categoryId: z.string().optional(),
  destinationAccountId: z.string().optional(),
  occurredAt: z.string().min(1, 'Choose a transaction date'),
}).superRefine((entry, context) => {
  if (entry.type === 'TRANSFER' && !z.string().uuid().safeParse(entry.destinationAccountId).success) {
    context.addIssue({ code: 'custom', path: ['destinationAccountId'], message: 'Choose a destination account.' })
  }
  if (entry.type !== 'TRANSFER' && entry.destinationAccountId) {
    context.addIssue({ code: 'custom', path: ['destinationAccountId'], message: 'Only a transfer has a destination account.' })
  }
})

export type TransactionForm = z.infer<typeof transactionSchema>
