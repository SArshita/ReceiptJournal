import { describe, expect, it } from 'vitest'
import { transactionSchema } from './validation'

const validEntry = {
  title: 'Coffee with a friend',
  type: 'EXPENSE' as const,
  amount: '245.50',
  accountId: '79cfc750-c129-48ac-b5d0-f63c53caf75b',
  occurredAt: '2026-11-02T12:15',
}

describe('transaction entry validation', () => {
  it('accepts a positive INR amount without converting it to floating point', () => {
    expect(transactionSchema.safeParse(validEntry).success).toBe(true)
  })

  it('rejects zero, too many decimal places, and oversized amounts', () => {
    for (const amount of ['0', '0.00', '10.123', '10000000000000000']) {
      expect(transactionSchema.safeParse({ ...validEntry, amount }).success).toBe(false)
    }
  })

  it('requires a distinct destination when recording a transfer', () => {
    expect(transactionSchema.safeParse({ ...validEntry, type: 'TRANSFER' }).success).toBe(false)
    expect(transactionSchema.safeParse({
      ...validEntry,
      type: 'TRANSFER',
      destinationAccountId: '859b3495-8896-45f6-8a15-71589384a0a9',
    }).success).toBe(true)
  })
})
