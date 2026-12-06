import { expect, test } from '@playwright/test'

test('a new visitor can explore the product and open account creation', async ({ page }) => {
  await page.goto('/')
  await expect(page.getByRole('heading', { name: /a clearer picture/i })).toBeVisible()
  await expect(page.getByRole('link', { name: /start your journal/i })).toBeVisible()
  await page.getByRole('link', { name: /start your journal/i }).click()
  await expect(page).toHaveURL(/\/register$/)
  await expect(page.getByRole('heading', { name: 'Your fresh start.' })).toBeVisible()
  await expect(page.getByLabel('Email address')).toBeVisible()
})
