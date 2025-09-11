import React, { useState } from "react";
import axios from "axios";

type Props = { userId: number; onSaved: () => void };

export default function ProviderForm({ userId, onSaved }: Props) {
  const [form, setForm] = useState({
    companyName: "",
    contactPerson: "",
    corporateEmail: "",
    phone: "",
    serviceType: ""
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
      await axios.post("/api/register/provider", { userId, ...form });
      onSaved();
    } catch (e: any) {
      setErr(e?.response?.data?.message ?? "Error guardando datos");
    } finally { setLoading(false); }
  }

  return (
    <form onSubmit={submit} aria-labelledby="prov-title">
      <h2 id="prov-title" className="text-xl font-semibold mb-4">Datos de proveedor</h2>
      <div className="grid sm:grid-cols-2 gap-4">
        <div>
          <label className="label">Empresa</label>
          <input className="input" required value={form.companyName} onChange={e=>update("companyName", e.target.value)} />
        </div>
        <div>
          <label className="label">Persona de contacto</label>
          <input className="input" required value={form.contactPerson} onChange={e=>update("contactPerson", e.target.value)} />
        </div>
        <div>
          <label className="label">Email corporativo</label>
          <input className="input" type="email" required value={form.corporateEmail} onChange={e=>update("corporateEmail", e.target.value)} />
        </div>
        <div>
          <label className="label">Teléfono</label>
          <input className="input" required value={form.phone} onChange={e=>update("phone", e.target.value)} />
        </div>
        <div className="sm:col-span-2">
          <label className="label">Tipo de servicio</label>
          <input className="input" required value={form.serviceType} onChange={e=>update("serviceType", e.target.value)} />
        </div>
      </div>
      <div className="mt-6 flex gap-3">
        <button className="btn btn-primary" disabled={loading}>{loading ? "Guardando..." : "Continuar"}</button>
      </div>
      {err && <p className="mt-3 text-red-300 text-sm" role="alert">{err}</p>}
    </form>
  );
}