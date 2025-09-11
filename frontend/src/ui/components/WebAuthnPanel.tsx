import React, { useState } from "react";
import axios from "axios";

/**
 * WebAuthn Registration (Stub demo)
 * NOTE: This uses navigator.credentials.*; backend verification is a stub.
 * Replace with SimpleWebAuthn or full WebAuthn library later.
 */
export default function WebAuthnPanel({ userId }: { userId: number }) {
  const [supported, setSupported] = useState<boolean>(() => !!window.PublicKeyCredential);
  const [regOk, setRegOk] = useState<boolean | null>(null);

  async function register() {
    if (!supported) return;
    const { data: opts } = await axios.post("/api/webauthn/register/options", { userId });
    const publicKey: any = {
      challenge: base64ToArrayBuffer(opts.challengeBase64),
      rp: { name: "VIPKm", id: opts.rpId },
      user: {
        id: base64ToArrayBuffer(opts.userHandleBase64),
        name: `vipkm-${userId}`,
        displayName: `VIP User ${userId}`
      },
      pubKeyCredParams: [{ type: "public-key", alg: -7 }, { type: "public-key", alg: -257 }],
      timeout: 60000,
      authenticatorSelection: { userVerification: "preferred" },
      attestation: "none"
    };
    const cred: any = await (navigator as any).credentials.create({ publicKey });
    const attestationObject = arrayBufferToBase64(cred.response.attestationObject);
    const clientDataJSON = arrayBufferToBase64(cred.response.clientDataJSON);
    const credentialIdBase64 = arrayBufferToBase64(cred.rawId);
    const { data: verify } = await axios.post("/api/webauthn/register/verify", {
      userId, credentialIdBase64, attestationObjectBase64: attestationObject, clientDataJSONBase64: clientDataJSON
    });
    setRegOk(verify.registered);
  }

  return (
    <section className="vip-card p-4 mt-8" aria-labelledby="vip-login-title">
      <h3 id="vip-login-title" className="text-lg font-medium mb-2">VIP Login (WebAuthn)</h3>
      <p className="text-neutral-300 mb-3">
        Vincula tu llave de seguridad o dispositivo biométrico para una experiencia sin contraseñas.
      </p>
      <button className="btn btn-primary" onClick={register} disabled={!supported}>
        {supported ? "Registrar dispositivo" : "No compatible en este navegador"}
      </button>
      {regOk !== null && (
        <p className={`mt-3 text-sm ${regOk ? "text-emerald-300" : "text-red-300"}`}>
          {regOk ? "Dispositivo registrado" : "Fallo en el registro"}
        </p>
      )}
    </section>
  );
}

function base64ToArrayBuffer(b64: string) {
  const bin = atob(b64.replace(/_/g, "/").replace(/-/g, "+"));
  const buf = new ArrayBuffer(bin.length);
  const view = new Uint8Array(buf);
  for (let i = 0; i < bin.length; i++) view[i] = bin.charCodeAt(i);
  return buf;
}
function arrayBufferToBase64(buf: ArrayBuffer) {
  const bytes = new Uint8Array(buf);
  let str = "";
  for (let i = 0; i < bytes.length; i++) str += String.fromCharCode(bytes[i]);
  return btoa(str).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/,"");
}