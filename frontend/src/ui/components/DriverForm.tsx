import React, { useState } from "react";
import axios from "axios";

type Props = { userId: number; onSaved: () => void };

export default function DriverForm({ userId, onSaved }: Props) {
  const [form, setForm] = useState({
    nameOrNick: "",
    email: "",
    password: "",
    licenseStatus: "",
    hasFormalPhoto: true,
    hasVehiclePhotos: true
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
      await axios.post("/api/register/driver", { userId, ...form });
      onSaved();
    } catch (e: any) {
      setErr(e?.response?.data?.message ?? "Error guardando datos");
    } finally { setLoading(false); }
  }

  return (
    <form onSubmit={submit} aria-labelledby="driver-title">
      <h2 id="driver-title" className="text-xl font-semibold mb-4">Datos de conductor</h2>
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
          <input className="input" type="password" minLength={8} required value={form.password} onChange={e=>update("password", e.target.value)} />
        </div>
        <div>
          <label className="label">Estado de la licencia</label>
          <input className="input" required value={form.licenseStatus} onChange={e=>update("licenseStatus", e.target.value)} />
        </div>
        <div className="flex items-center gap-2">
          <input id="fp" type="checkbox" className="h-4 w-4" checked={form.hasFormalPhoto} onChange={e=>update("hasFormalPhoto", e.target.checked)} />
          <label htmlFor="fp" className="label">Foto formal cargada</label>
        </div>
        <div className="flex items-center gap-2">
          <input id="vp" type="checkbox" className="h-4 w-4" checked={form.hasVehiclePhotos} onChange={e=>update("hasVehiclePhotos", e.target.checked)} />
          <label htmlFor="vp" className="label">Fotos del vehículo cargadas</label>
        </div>
      </div>
      <div className="mt-6 flex gap-3">
        <button className="btn btn-primary" disabled={loading}>{loading ? "Guardando..." : "Continuar"}</button>
      </div>
      {err && <p className="mt-3 text-red-300 text-sm" role="alert">{err}</p>}
    </form>
  );
}