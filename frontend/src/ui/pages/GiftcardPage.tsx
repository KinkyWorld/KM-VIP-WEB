import React, { useEffect, useState } from "react";
import axios from "axios";

type Balance = { userId: number; balanceCents: number; currency: string };

export default function GiftcardPage({ userId }: { userId: number }) {
  const [balance, setBalance] = useState<Balance | null>(null);
  const [plan, setPlan] = useState("Bronze");
  const [amountCents, setAmountCents] = useState(2000);
  const [genKey, setGenKey] = useState<string | null>(null);
  const [expiryMinutes, setExpiryMinutes] = useState(120);
  const [checkKey, setCheckKey] = useState("");
  const [keyStatus, setKeyStatus] = useState<any>(null);

  async function loadBalance() {
    const res = await axios.get(`/api/giftcard/wallet/${userId}/balance`);
    setBalance(res.data);
  }

  useEffect(() => { loadBalance(); }, []);

  async function purchase() {
    await axios.post("/api/giftcard/purchase", { userId, plan, amountCents });
    await loadBalance();
  }

  async function generateKey() {
    const res = await axios.post("/api/giftcard/generate-key", { userId, expiryMinutes });
    setGenKey(res.data.redemptionKey);
  }

  async function status() {
    const res = await axios.get(`/api/giftcard/key/${encodeURIComponent(checkKey)}/status`, { params: { userId }});
    setKeyStatus(res.data);
  }

  async function validate() {
    const res = await axios.post("/api/giftcard/validate-key", { userId, redemptionKey: checkKey });
    setKeyStatus(res.data);
  }

  return (
    <div>
      <h2 className="text-2xl font-semibold mb-6">Giftcards & Wallet</h2>

      <section className="vip-card p-4 mb-6" aria-labelledby="balance-title">
        <h3 id="balance-title" className="text-lg font-medium mb-2">Saldo</h3>
        <p className="text-neutral-300">
          {balance ? `€ ${(balance.balanceCents/100).toFixed(2)} ${balance.currency}` : "Cargando..."}
        </p>
      </section>

      <section className="vip-card p-4 mb-6" aria-labelledby="purchase-title">
        <h3 id="purchase-title" className="text-lg font-medium mb-3">Comprar Giftcard</h3>
        <div className="grid sm:grid-cols-3 gap-3">
          <div>
            <label className="label">Plan</label>
            <select className="input" value={plan} onChange={e=>setPlan(e.target.value)}>
              {["Bronze","Silver","Gold","Luxe"].map(p => <option key={p} value={p}>{p}</option>)}
            </select>
          </div>
          <div>
            <label className="label">Importe (€)</label>
            <input className="input" type="number" min={1}
              value={amountCents/100}
              onChange={e=>setAmountCents(Math.round(Number(e.target.value)*100))} />
          </div>
          <div className="flex items-end">
            <button onClick={purchase} className="btn btn-primary w-full">Comprar</button>
          </div>
        </div>
      </section>

      <section className="vip-card p-4 mb-6" aria-labelledby="key-title">
        <h3 id="key-title" className="text-lg font-medium mb-3">Generar Clave de Redención</h3>
        <div className="grid sm:grid-cols-3 gap-3">
          <div>
            <label className="label">Expira en (min)</label>
            <input className="input" type="number" min={1} max={10080} value={expiryMinutes} onChange={e=>setExpiryMinutes(Number(e.target.value))}/>
          </div>
          <div className="flex items-end">
            <button onClick={generateKey} className="btn btn-primary w-full">Generar clave</button>
          </div>
          <div className="sm:col-span-3">
            {genKey && (
              <div className="bg-neutral-900 border border-neutral-700 rounded-lg p-3 text-xs break-all">
                Clave: {genKey}
              </div>
            )}
          </div>
        </div>
      </section>

      <section className="vip-card p-4" aria-labelledby="status-title">
        <h3 id="status-title" className="text-lg font-medium mb-3">Estado de Clave</h3>
        <div className="grid sm:grid-cols-3 gap-3">
          <div className="sm:col-span-2">
            <label className="label">Clave</label>
            <input className="input" value={checkKey} onChange={e=>setCheckKey(e.target.value)} placeholder="VIP-XXXX..." />
          </div>
          <div className="flex items-end gap-2">
            <button onClick={status} className="btn btn-ghost">Consultar</button>
            <button onClick={validate} className="btn btn-primary">Validar</button>
          </div>
          {keyStatus && (
            <div className="sm:col-span-3 bg-neutral-900 border border-neutral-700 rounded-lg p-3 text-sm">
              <pre className="whitespace-pre-wrap">{JSON.stringify(keyStatus, null, 2)}</pre>
            </div>
          )}
        </div>
      </section>
    </div>
  );
}