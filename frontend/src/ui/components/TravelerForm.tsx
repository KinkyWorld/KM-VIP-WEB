import React, { useState } from "react";
import axios from "axios";

type Props = { userId: number; onSaved: () => void };

export default function TravelerForm({ userId, onSaved }: Props) {
  const [form, setForm] = useState({
    nameOrNick: "",
    email: "",
    password: "",
    age: 25,
    travelPin: "",
    secretWord: ""
  });
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState<string | null>(null);

  function update<K extends keyof typeof form>(k: K, v: any) {
    setForm({ ...form, [k]: v });
  }

  async function submit(e: React.FormEvent) {
    e.preventDefault();
    setLoading(true); setErr(null);
    try {
      await axios.post("/api/register/traveler", { userId, ...form });
      onSaved();
    } catch (e: any) {
      setErr(e?.response?.data?.message ?? "Error guardando datos");
    } finally { setLoading(false); }
  }

  return (
    <form onSubmit={submit} aria-labelledby="trav-title">
      <h2 id="trav-title" className="text-xl font-semibold mb-4">Datos de viajero</h2>
      <div className="grid sm:grid-cols-2 gap-4">
        <div>
          <label className="label">Nombre o Alias</label>
          <input className="input" required value={form.nameOrNick} onChange={e=>update("nameOrNick", e.target.value)} />
        </div>
        <div>
          <label className="label">Email</label>
          <input className="input" type="email" required value={form.email} onChange={e=>update("email", e.target.value)} />
        </div>
        <div>
          <label className="label">Password</label>
          <input className="input" type="password" required minLength={8} value={form.password} onChange={e=>update("password", e.target.value)} />
        </div>
        <div>
          <label className="label">Edad</label>
          <input className="input" type="number" min={16} max={120} required value={form.age} onChange={e=>update("age", Number(e.target.value))} />
        </div>
        <div>
          <label className="label">PIN de viaje (4–8 dígitos)</label>
          <input className="input" inputMode="numeric" pattern="\\d{4,8}" required value={form.travelPin} onChange={e=>update("travelPin", e.target.value)} />
        </div>
        <div>
          <label className="label">Palabra secreta</label>
          <input className="input" required value={form.secretWord} onChange={e=>update("secretWord", e.target.value)} />
        </div>
      </div>
      <div className="mt-6 flex gap-3">
        <button className="btn btn-primary" disabled={loading}>{loading ? "Guardando..." : "Continuar"}</button>
      </div>
      {err && <p className="mt-3 text-red-300 text-sm" role="alert">{err}</p>}
    </form>
  );
}