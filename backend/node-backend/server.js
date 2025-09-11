// Lenguaje: JavaScript (Node/Express) | Propósito: API demo con RateLimit, WebAuthn y sesión JWT/refresh | Fecha: 11-09-2025

/* Seguridad y utilidades base */
const express = require('express')
const cors = require('cors')
const helmet = require('helmet')
const rateLimit = require('express-rate-limit')
const { RedisStore } = require('rate-limit-redis')
const Redis = require('ioredis')
const { v4: uuidv4 } = require('uuid')
const base64url = require('base64url')
const dotenv = require('dotenv')
const jwt = require('jsonwebtoken')
dotenv.config()

/* WebAuthn (registro/autenticación) */
const {
  generateRegistrationOptions,
  verifyRegistrationResponse,
  generateAuthenticationOptions,
  verifyAuthenticationResponse,
} = require('@simplewebauthn/server')

const app = express()
app.set('trust proxy', 1)
app.use(helmet({ contentSecurityPolicy: false }))
app.use(express.json({ limit: '1mb' }))
app.use(cors({
  origin: ['http://localhost:5173'], // permitir frontend local
  credentials: true,
  methods: ['GET','POST','PUT','DELETE','OPTIONS'],
  allowedHeaders: ['Content-Type','Authorization','X-CSRF-Token']
}))
app.options('*', cors())

/* Rate limiting: global + auth; Redis si REDIS_URL definido */
function createLimiter({ windowMs, max, message }) {
  const redisUrl = process.env.REDIS_URL
  if (redisUrl) {
    const client = new Redis(redisUrl)
    return rateLimit({
      windowMs, max, standardHeaders: true, legacyHeaders: false, message,
      store: new RedisStore({ sendCommand: (...args) => client.call(...args) }),
      keyGenerator: (req) => req.ip || 'unknown',
    })
  }
  return rateLimit({
    windowMs, max, standardHeaders: true, legacyHeaders: false, message,
    keyGenerator: (req) => req.ip || 'unknown',
  })
}
const globalLimiter = createLimiter({ windowMs: 15 * 60 * 1000, max: 300, message: 'Demasiadas solicitudes' })
const authLimiter = createLimiter({ windowMs: 10 * 60 * 1000, max: 30, message: 'Demasiados intentos de autenticación' })
app.use('/api', globalLimiter)

/* Store en memoria para demo (sustituir por DB en prod) */
const db = { users: new Map() } // userId -> { id, username, credentials: [{id,pubKey,counter}], currentChallenge }

/* Parametría WebAuthn */
const rpID = process.env.RP_ID || 'localhost'
const origin = process.env.WEBAUTHN_ORIGIN || 'http://localhost:5173'
const rpName = process.env.RP_NAME || 'KM VIP WEB'

/* Helpers de usuario */
function getUser(userId) {
  let user = db.users.get(userId)
  if (!user) {
    user = { id: userId, username: userId, credentials: [], currentChallenge: undefined }
    db.users.set(userId, user)
  }
  return user
}

/* Registro: opciones */
app.post('/api/webauthn/registration/options', authLimiter, async (req, res) => {
  try {
    const { userId, username } = req.body || {}
    if (!userId || !username) return res.status(400).json({ error: 'userId y username requeridos' })
    const user = getUser(userId); user.username = username
    const options = await generateRegistrationOptions({
      rpName, rpID, userID: user.id, userName: user.username, attestationType: 'none',
      excludeCredentials: user.credentials.map(c => ({ id: base64url.toBuffer(c.id), type: 'public-key' })),
      authenticatorSelection: { residentKey: 'preferred', userVerification: 'preferred' },
    })
    user.currentChallenge = options.challenge
    return res.json(options)
  } catch (e) { return res.status(500).json({ error: 'Error generando opciones' }) }
})

/* Registro: verificación */
app.post('/api/webauthn/registration/verify', authLimiter, async (req, res) => {
  try {
    const { userId, attResp } = req.body || {}
    const user = getUser(userId)
    if (!user?.currentChallenge) return res.status(400).json({ error: 'Sin challenge activo' })
    const verification = await verifyRegistrationResponse({
      response: attResp, expectedChallenge: user.currentChallenge, expectedOrigin: origin, expectedRPID: rpID,
    })
    if (!verification.verified || !verification.registrationInfo) {
      return res.status(400).json({ error: 'Registro no verificado' })
    }
    const { credentialPublicKey, credentialID, counter } = verification.registrationInfo
    const credIdB64 = base64url(credentialID)
    if (!user.credentials.some(c => c.id === credIdB64)) {
      user.credentials.push({ id: credIdB64, pubKey: base64url(credentialPublicKey), counter })
    }
    user.currentChallenge = undefined
    return res.json({ ok: true, credentials: user.credentials.map(c => c.id) })
  } catch (e) { return res.status(500).json({ error: 'Error verificando registro' }) }
})

/* Login: opciones */
app.post('/api/webauthn/authentication/options', authLimiter, async (req, res) => {
  try {
    const { userId } = req.body || {}
    const user = getUser(userId)
    if (!user || user.credentials.length === 0) return res.status(400).json({ error: 'Usuario sin credenciales' })
    const options = await generateAuthenticationOptions({
      rpID, userVerification: 'preferred',
      allowCredentials: user.credentials.map(c => ({ id: base64url.toBuffer(c.id), type: 'public-key' })),
    })
    user.currentChallenge = options.challenge
    return res.json(options)
  } catch (e) { return res.status(500).json({ error: 'Error generando opciones' }) }
})

/* Login: verificación + emisión de sesión (JWT + refresh cookie) */
app.post('/api/webauthn/authentication/verify', authLimiter, async (req, res) => {
  try {
    const { userId, authResp } = req.body || {}
    const user = getUser(userId)
    if (!user?.currentChallenge) return res.status(400).json({ error: 'Sin challenge activo' })
    const cred = user.credentials.find(c => c.id === authResp?.id)
    if (!cred) return res.status(400).json({ error: 'Credencial no encontrada' })
    const verification = await verifyAuthenticationResponse({
      response: authResp, expectedChallenge: user.currentChallenge, expectedOrigin: origin, expectedRPID: rpID,
      authenticator: { credentialID: base64url.toBuffer(cred.id), credentialPublicKey: base64url.toBuffer(cred.pubKey), counter: cred.counter },
    })
    if (!verification.verified || !verification.authenticationInfo) return res.status(401).json({ error: 'Autenticación fallida' })
    cred.counter = verification.authenticationInfo.newCounter
    user.currentChallenge = undefined
    const refresh = newRefresh(); SESS.refreshStore.set(refresh, user.id || userId)
    const access = issueAccess(user.id || userId, { amr: 'webauthn' })
    res.setHeader('Set-Cookie', refreshCookie(refresh, 7))
    return res.json({ ok: true, accessToken: access })
  } catch (e) { return res.status(500).json({ error: 'Error verificando autenticación' }) }
})

/* Salud */
app.get('/api/health', (req, res) => res.json({ ok: true, id: uuidv4() }))

/* Config sesión (JWT/refresh) */
const SESS = {
  refreshStore: new Map(),
  jwtSecret: process.env.JWT_SECRET || 'dev-secret-change',
  accessMinutes: parseInt(process.env.ACCESS_MINUTES || '10', 10),
  cookieDomain: process.env.COOKIE_DOMAIN || 'localhost',
  cookieSecure: (process.env.COOKIE_SECURE || 'false') === 'true'
}
function issueAccess(sub, claims = {}) {
  const exp = Math.floor(Date.now()/1000) + SESS.accessMinutes*60
  return jwt.sign({ sub, ...claims, exp }, SESS.jwtSecret, { algorithm: 'HS256' })
}
function newRefresh() { return base64url(Buffer.from(require('crypto').randomBytes(48))) }
function refreshCookie(value, maxAgeDays) {
  return `refresh_token=${value}; HttpOnly; SameSite=Lax; Path=/api; Domain=${SESS.cookieDomain}; Max-Age=${maxAgeDays*86400}; ${SESS.cookieSecure?'Secure;':''}`
}

/* CSRF: cookie y validación simple para métodos no seguros */
app.get('/api/csrf', (req, res) => {
  const token = base64url(Buffer.from(require('crypto').randomBytes(24)))
  res.setHeader('Set-Cookie', `XSRF-TOKEN=${token}; Path=/; SameSite=Lax; ${SESS.cookieSecure?'Secure;':''}`)
  res.json({ token })
})
app.use((req, res, next) => {
  if (!req.path.startsWith('/api')) return next()
  if (['GET','HEAD','OPTIONS'].includes(req.method)) return next()
  const header = req.get('X-CSRF-Token')
  const cookie = (req.headers.cookie||'').split('; ').find(c=>c.startsWith('XSRF-TOKEN='))?.split('=')[1]
  if (cookie && header && cookie === header) return next()
  return res.status(403).json({ error: 'CSRF' })
})

/* Sesión: refresh y logout */
app.post('/api/session/refresh', (req, res) => {
  const refresh = (req.headers.cookie||'').split('; ').find(c=>c.startsWith('refresh_token='))?.split('=')[1]
  if (!refresh) return res.status(401).json({ error: 'no refresh' })
  const user = SESS.refreshStore.get(refresh)
  if (!user) return res.status(401).json({ error: 'invalid refresh' })
  SESS.refreshStore.delete(refresh)
  const newRef = newRefresh(); SESS.refreshStore.set(newRef, user)
  const access = issueAccess(user, { amr: 'webauthn' })
  res.setHeader('Set-Cookie', refreshCookie(newRef, 7))
  res.json({ accessToken: access })
})
app.post('/api/session/logout', (req, res) => {
  res.setHeader('Set-Cookie', `refresh_token=; Path=/api; HttpOnly; Max-Age=0; SameSite=Lax; Domain=${SESS.cookieDomain}; ${SESS.cookieSecure?'Secure;':''}`)
  res.json({ ok: true })
})

/* Inicio del servidor */
const port = process.env.PORT || 8080
app.listen(port, () => console.log(`API en http://localhost:${port} (RP_ID=${rpID})`))

<!-- Lenguaje: XML | Propósito: Logs JSON para observabilidad | Fecha: 11-09-2025 -->
<configuration>
  <appender name="JSON" class="ch.qos.logback.core.ConsoleAppender">
    <encoder class="net.logstash.logback.encoder.LogstashEncoder"/>
  </appender>
  <root level="INFO"><appender-ref ref="JSON"/></root>
</configuration>