// Lenguaje: TypeScript | Propósito: E2E WebAuthn (registro+login) con autenticador virtual | Fecha: 11-09-2025
import { test, expect } from '@playwright/test'

const API = 'http://localhost:8081'

test.describe('WebAuthn end-to-end', () => {
  test('registro y login con virtual authenticator', async ({ page, context }) => {
    // Virtual authenticator
    const cdp = await context.newCDPSession(page)
    await cdp.send('WebAuthn.enable')
    await cdp.send('WebAuthn.addVirtualAuthenticator', {
      options: {
        protocol: 'ctap2', transport: 'usb',
        hasResidentKey: true, hasUserVerification: true, isUserVerified: true
      }
    })

    const username = `e2e_${Date.now()}@km.local`
    await page.goto('/')

    // Helpers en el navegador
    await page.exposeFunction('b64uToBuf', (b64u: string) => {
      const pad = (s: string) => s.replace(/-/g, '+').replace(/_/g, '/')
      const str = pad(b64u)
      const bin = Buffer.from(str, 'base64')
      return bin
    })
    await page.exposeFunction('bufToB64u', (buf: ArrayBuffer) => {
      const b = Buffer.from(buf)
      return b.toString('base64').replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/,'')
    })

    // Registro
    const reg = await page.evaluate(async ({ API, username }) => {
      // 1) opciones
      const o = await fetch(`${API}/api/webauthn/registration/options`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username })
      }).then(r=>r.json())

      // 2) transformar a PublicKeyCredentialCreationOptions
      const pubKey: any = { ...o.publicKey }
      pubKey.challenge = await (window as any).b64uToBuf(pubKey.challenge)
      pubKey.user.id = await (window as any).b64uToBuf(pubKey.user.id)
      if (pubKey.excludeCredentials) {
        pubKey.excludeCredentials = await Promise.all(pubKey.excludeCredentials.map(async (d: any) => ({ ...d, id: await (window as any).b64uToBuf(d.id) })))
      }

      // 3) navigator.credentials.create
      const cred: any = await navigator.credentials.create({ publicKey: pubKey })
      const attResp = {
        id: cred.id,
        rawId: await (window as any).bufToB64u(cred.rawId),
        response: {
          clientDataJSON: await (window as any).bufToB64u(cred.response.clientDataJSON),
          attestationObject: await (window as any).bufToB64u((cred.response as any).attestationObject)
        },
        type: cred.type,
        clientExtensionResults: cred.getClientExtensionResults()
      }

      // 4) verificar
      const v = await fetch(`${API}/api/webauthn/registration/verify`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, attResp })
      }).then(r=>r.json())
      return v
    }, { API, username })

    expect(reg.ok).toBeTruthy()

    // Login
    const login = await page.evaluate(async ({ API, username }) => {
      // 1) opciones auth
      const o = await fetch(`${API}/api/webauthn/authentication/options`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username })
      }).then(r=>r.json())

      const req: any = { ...o.publicKey }
      req.challenge = await (window as any).b64uToBuf(req.challenge)
      if (req.allowCredentials) {
        req.allowCredentials = await Promise.all(req.allowCredentials.map(async (d: any) => ({ ...d, id: await (window as any).b64uToBuf(d.id) })))
      }

      // 2) navigator.credentials.get
      const cred: any = await navigator.credentials.get({ publicKey: req })
      const authResp = {
        id: cred.id,
        rawId: await (window as any).bufToB64u(cred.rawId),
        response: {
          clientDataJSON: await (window as any).bufToB64u(cred.response.clientDataJSON),
          authenticatorData: await (window as any).bufToB64u((cred.response as any).authenticatorData),
          signature: await (window as any).bufToB64u((cred.response as any).signature),
          userHandle: cred.response.userHandle ? await (window as any).bufToB64u((cred.response as any).userHandle) : null
        },
        type: cred.type,
        clientExtensionResults: cred.getClientExtensionResults()
      }

      // 3) verificar
      const v = await fetch(`${API}/api/webauthn/authentication/verify`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, authResp })
      }).then(r=>r.json())
      return v
    }, { API, username })

    expect(login.ok).toBeTruthy()
    expect(login.accessToken).toBeTruthy()
  })
})