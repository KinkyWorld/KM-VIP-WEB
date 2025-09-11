import React, { useState } from "react";
import axios from "axios";

type Props = {
  onCreated: (userId: number, role: string) => void;
};

export default function RoleSelection({ onCreated }: Props) {
  const [role, setRole] = useState("Rider");
  const [loading, setLoading] = useState(false);
  const [err, setErr] = useState<string | null>(null);

  async function submit() {
    setLoading(true); setErr(null);
    try {
      const res = await axios.post("/api/register/role", { role });
      onCreated(res.data.id, role);
    } catch (e: any) {
      setErr(e?.response?.data?.message ?? "Error creando usuario");
    } finally {
      setLoading(false);
    }
  }

  return (
    <section aria-labelledby="role-title">
      <h2 id="role-title" className="text-xl font-semibold mb-4">Selecciona tu rol</h2>
      <div role="radiogroup" aria-label="Role Selection" className="grid sm:grid-cols-3 gap-3">
        {["Rider","Driver","Provider"].map(r => (
          <label key={r} className={`btn btn-ghost ${role===r ? "ring-2 ring-vipGold" : ""}`}>
            <input
              type="radio"
              name="role"
              className="sr-only"
              checked={role===r}
              onChange={() => setRole(r)}
              aria-checked={role===r}
            />
            {r}
          </label>
        ))}
      </div>
      <div className="mt-6">
        <button onClick={submit} className="btn btn-primary" disabled={loading}>
          {loading ? "Creando..." : "Continuar"}
        </button>
      </div>
      {err && <p className="mt-3 text-red-300 text-sm" role="alert">{err}</p>}
    </section>
  );
}