// Lenguaje: TypeScript | Propósito: E2E WebAuthn con UI (si hay botón) | Fecha: 11-09-2025
import { test, expect } from '@playwright/test'

test('UI: registro/login con Passkey si hay botón', async ({ page, context }) => {
  const cdp = await context.newCDPSession(page)
  await cdp.send('WebAuthn.enable')
  await cdp.send('WebAuthn.addVirtualAuthenticator', {
    options: { protocol: 'ctap2', transport: 'usb', hasResidentKey: true, hasUserVerification: true, isUserVerified: true }
  })

  await page.goto('/')
  const btnRegister = page.getByRole('button', { name: /registr.*passkey/i })
  if (await btnRegister.count() === 0) test.skip(true, 'No hay botón de registro con Passkey en la UI actual')

  const username = `ui_${Date.now()}@km.local`
  const userInput = page.getByRole('textbox', { name: /usuario|email/i })
  if (await userInput.count()) await userInput.fill(username)

  await btnRegister.click()
  await expect(page.getByText(/registrad[o|a]|bienvenido/i)).toBeVisible({ timeout: 15000 })

  const btnLogin = page.getByRole('button', { name: /login|acceder.*passkey/i })
  if (await btnLogin.count()) {
    await btnLogin.click()
    await expect(page.getByText(/autenticad[oa]|sesión iniciada/i)).toBeVisible({ timeout: 15000 })
  }
})