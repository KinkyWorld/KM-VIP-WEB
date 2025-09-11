## Phase 2 – What changed (quick)

- Postgres-first with Flyway: JPA `ddl-auto: validate`, Flyway V2 creates `users`, V1 already created wallet/key/audit.
- Group B deepened:
  - Append-only ledger endpoints unchanged; new `/api/giftcard/reconcile/{userId}` for balance checks.
- Rate limits: Bucket4j for `/api/register/send-otp` and `/api/giftcard/**`.
- WebAuthn upgrade path:
  - Server: webauthn4j config + new `/api/webauthn2/*` endpoints (verification TODO wire-up).
  - Frontend: SimpleWebAuthn flows for registration/authentication (working browser side).
- Router in frontend prepared; Storybook scripts wired (you can add stories next).

Run
- `docker compose up -d` (Postgres + Adminer)
- Backend: `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev`
- Frontend: `pnpm i && pnpm dev`

Next (Phase 3 – if you say “go”)
1) WebAuthn real verification:
   - Persist public key credential (attested public key) and sign counter.
   - Verify assertions with webauthn4j; bind session/JWT after success.
2) Giftcard “use key” on trip end (E4):
   - Debit wallet with fare; mark key USED; audit.
3) Storybook + tokens:
   - Add .storybook config; component stories for RoleSelection, Forms, Wallet cards; a11y addon.
4) Security hardening:
   - Strict CORS by env; Helmet-like headers; token rotation; add mTLS notes.
5) CI:
   - GH Actions: build, test (backend + frontend), OWASP dependency scan, Lighthouse CI.