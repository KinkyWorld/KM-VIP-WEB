// Lenguaje: TypeScript | Propósito: E2E carga y WebAuthn virtual | Fecha: 11-09-2025
import { test, expect } from '@playwright/test'

test('designer carga y exporta', async ({ page, context }) => {
  await page.goto('/vip/designer')
  await expect(page.getByText('Configurar tarjeta')).toBeVisible()
  await page.getByRole('button', { name: 'Guardar' }).click()
  await expect(page.getByText(/Guardado v\d+/)).toBeVisible()
})

test('mock WebAuthn flow', async ({ page, context }) => {
  const client = await context.newCDPSession(page)
  await client.send('WebAuthn.enable')
  await client.send('WebAuthn.addVirtualAuthenticator', {
    options: { protocol: 'ctap2', transport: 'usb', hasResidentKey: true, hasUserVerification: true, isUserVerified: true }
  })
  await page.goto('/')
  // Aquí dispararías tu flujo de login/registro según la UI actual
  // e.g., await page.getByRole('button', { name: 'Login con Passkey' }).click()
})