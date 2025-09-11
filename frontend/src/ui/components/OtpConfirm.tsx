import React, { useState } from "react";
import axios from "axios";

type Props = { userId: number; onConfirmed: (authToken: string) => void };

export default function OtpConfirm({ userId, onConfirmed }: Props) {
  const [code, setCode] = useState("");
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState<string | null>(null);

  async function confirm(e: React.FormEvent) {
    e.preventDefault();
    setLoading(true); setErr(null);
    try {
      const res = await axios.post("/api/register/confirm-otp", { userId, code });
      onConfirmed(res.data.authToken);
    } catch (e:any) {
      setErr(e?.response?.data?.message ?? "Código inválido o caducado");
    } finally { setLoading(false); }
  }

  return (
    <form onSubmit={confirm} aria-labelledby="otp-confirm-title">
      <h2 id="otp-confirm-title" className="text-xl font-semibold mb-2">Introduce el código</h2>
      <div className="max-w-xs">
        <label className="label">Código de 4–6 dígitos</label>
        <input className="input" required inputMode="numeric" pattern="\\d{4,6}" value={code} onChange={e=>setCode(e.target.value)} aria-describedby="otp-help" />
        <small id="otp-help" className="text-neutral-400">Caduca en 10 minutos.</small>
      </div>
      <div className="mt-4">
        <button className="btn btn-primary" disabled={loading}>
          {loading ? "Validando..." : "Validar"}
        </button>
      </div>
      {err && <p className="mt-3 text-red-300 text-sm" role="alert">{err}</p>}
    </form>
  );
}