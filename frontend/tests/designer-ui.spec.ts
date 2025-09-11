// Lenguaje: TypeScript | Propósito: E2E UI diseñador (guardar + exportar) | Fecha: 11-09-2025
import { test, expect } from '@playwright/test'

test('VIP Designer: guarda y exporta PDF', async ({ page }) => {
  await page.goto('/vip/designer')
  await expect(page.getByText('Configurar tarjeta')).toBeVisible()

  const name = `KM VIP ${Date.now()}`
  await page.getByLabel('Nombre').fill(name)
  await page.getByRole('button', { name: 'Guardar' }).click()
  await expect(page.getByText(/Guardado v\d+/)).toBeVisible()

  const [download] = await Promise.all([
    page.waitForEvent('download'),
    page.getByRole('button', { name: 'Exportar PDF' }).click()
  ])
  const filename = await download.suggestedFilename()
  expect(filename).toMatch(/^VIP-.*\.pdf$/)
})