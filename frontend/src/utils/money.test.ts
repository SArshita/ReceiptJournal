import { describe, expect, it } from 'vitest'
import { formatIndianCurrency } from './money'

describe('Indian currency presentation', () => {
  it('uses the Indian numbering system and preserves paise', () => {
    const formatted = formatIndianCurrency(123456.78).replace(/\u00a0/g, ' ')
    expect(formatted).toContain('1,23,456.78')
    expect(formatted).toContain('₹')
  })
})
