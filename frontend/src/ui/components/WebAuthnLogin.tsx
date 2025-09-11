import React, { useState } from "react";
import axios from "axios";
import { startRegistration, startAuthentication } from "@simplewebauthn/browser";

export default function WebAuthnLogin({ userId }: { userId: number }) {
  const [msg, setMsg] = useState<string | null>(null);

  async function register() {
    setMsg(null);
    const { data: opts } = await axios.post("/api/webauthn3/register/options", { userId });
    const att = await startRegistration({
      challenge: opts.challenge,
      rp: { id: opts.rpId, name: "VIPKm" },
      user: { id: opts.userHandle, name: `vipkm-${userId}`, displayName: `VIP User ${userId}` },
      pubKeyCredParams: [{ type: "public-key", alg: -7 }, { type: "public-key", alg: -257 }],
      authenticatorSelection: { userVerification: "preferred" },
      attestation: "none",
    } as any);
    const res = await axios.post("/api/webauthn3/register/verify", {
      userId,
      credentialId: att.id,
      clientDataJSON: att.response.clientDataJSON,
      attestationObject: att.response.attestationObject
    });
    setMsg(res.data.ok ? "Dispositivo registrado" : "Fallo de registro");
  }

  async function login() {
    setMsg(null);
    const { data: opts } = await axios.post("/api/webauthn3/authenticate/options", { userId });
    const assertion = await startAuthentication({ challenge: opts.challenge, rpId: opts.rpId } as any);
    const res = await axios.post("/api/webauthn3/authenticate/verify", {
      userId,
      credentialId: assertion.id,
      clientDataJSON: assertion.response.clientDataJSON,
      authenticatorData: assertion.response.authenticatorData,
      signature: assertion.response.signature
    });
    setMsg(res.data.ok ? "Autenticado con WebAuthn" : "Fallo de autenticación");
  }

  return (
    <section className="vip-card p-4 mt-6">
      <h3 className="text-lg font-medium mb-2">VIP Login sin contraseña</h3>
      <div className="flex gap-2">
        <button className="btn btn-primary" onClick={register}>Registrar dispositivo</button>
        <button className="btn btn-ghost" onClick={login}>Autenticarse</button>
      </div>
      {msg && <p className="mt-3 text-sm text-neutral-300">{msg}</p>}
    </section>
  );
}