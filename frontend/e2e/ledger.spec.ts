import { expect, type Page, test } from '@playwright/test'

const openPage = (page: Page, name: string) =>
  page.getByRole('navigation').getByRole('link', { name }).click()

async function openBooks(page: Page) {
  await page.goto('/')
  await page.getByRole('link', { name: 'Create an account' }).click()
  await page.getByLabel('Your name').fill('Leyla')
  await page.getByLabel('Email').fill(`${crypto.randomUUID()}@example.com`)
  await page.getByLabel('Password').fill('a-long-password')
  await page.getByLabel('Company').fill('Corner Shop')
  await page.getByRole('button', { name: 'Create account' }).click()
  await expect(page.getByRole('heading', { name: 'Open the books.' })).toBeVisible()
}

async function choose(page: Page, label: string, option: string) {
  await page.getByRole('combobox', { name: label }).click()
  await page.getByRole('option', { name: option }).filter({ visible: true }).click()
  await expect(page.getByRole('option').filter({ visible: true })).toHaveCount(0)
}

async function openAccount(page: Page, name: string, type: string) {
  await page.getByRole('button', { name: 'Open an account' }).click()
  const dialog = page.getByRole('dialog', { name: 'Open an account' })
  await dialog.getByLabel('Name').fill(name)
  await choose(page, 'Type', type)
  await dialog.getByRole('button', { name: 'Open account' }).click()
  await expect(dialog).toBeHidden()
  await expect(page.getByRole('link', { name })).toBeVisible()
}

test('a sale is posted, reversed and checked', async ({ page }) => {
  await openBooks(page)
  await openPage(page, 'Accounts')
  await openAccount(page, 'Bank', 'Asset')
  await openAccount(page, 'Sales', 'Revenue')

  await openPage(page, 'Overview')
  await page.getByRole('button', { name: 'Post a transaction' }).click()
  const draft = page.getByRole('dialog', { name: 'Post a transaction' })
  await draft.getByLabel('What happened').fill('First sale')
  await choose(page, 'Account, line 1', 'Bank')
  await draft.getByLabel('Debit, line 1').fill('1,250.50')
  await choose(page, 'Account, line 2', 'Sales')
  await draft.getByLabel('Credit, line 2').fill('1,250')
  await expect(draft.getByText('0.50 is missing on the credit side')).toBeVisible()
  await expect(draft.getByRole('button', { name: 'Post' })).toBeDisabled()
  await draft.getByLabel('Credit, line 2').fill('1,250.50')
  await draft.getByRole('button', { name: 'Post' }).click()
  await expect(page.getByRole('heading', { name: 'The books balance.' })).toBeVisible()
  await expect(page.getByRole('link', { name: 'Bank 1,250.50' })).toBeVisible()

  await openPage(page, 'Transactions')
  await page.getByRole('button', { name: /First sale/ }).click()
  const sale = page.getByRole('dialog', { name: 'First sale' })
  await sale.getByRole('button', { name: 'Reverse it' }).click()
  await sale.getByLabel('Why do you reverse it?').fill('Wrong amount')
  await sale.getByRole('button', { name: 'Reverse', exact: true }).click()
  await expect(page.getByRole('button', { name: /Reversal: Wrong amount/ })).toBeVisible()

  await openPage(page, 'Checks')
  await page.getByRole('button', { name: 'Check every account' }).click()
  await expect(page.getByText('All 2 accounts match their entries.')).toBeVisible()

  await openPage(page, 'History')
  await expect(page.getByText('Reversed a transaction: Wrong amount')).toBeVisible()
  await expect(page.getByText('Posted First sale')).toBeVisible()
})
