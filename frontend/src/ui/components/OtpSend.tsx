import React, { useState } from "react";
import axios from "axios";

type Props = { userId: number; onSent: () => void };

export default function OtpSend({ userId, onSent }: Props) {
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState<string | null>(null);

  async function send() {
    setLoading(true); setErr(null);
    try {
      await axios.post("/api/register/send-otp", { userId });
      onSent();
    } catch (e:any) {
      setErr(e?.response?.data?.message ?? "No se pudo enviar el código");
    } finally { setLoading(false); }
  }

  return (
    <section aria-labelledby="otp-send-title">
      <h2 id="otp-send-title" className="text-xl font-semibold mb-2">Verificación</h2>
      <p className="text-neutral-300 mb-4">
        Te enviaremos un código de verificación (OTP) por SMS o Email.
      </p>
      <button onClick={send} className="btn btn-primary" disabled={loading}>
        {loading ? "Enviando..." : "Enviar código"}
      </button>
      {err && <p className="mt-3 text-red-300 text-sm" role="alert">{err}</p>}
    </section>
  );
}