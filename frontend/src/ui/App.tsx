import React, { useState } from "react";
import RoleSelection from "./components/RoleSelection";
import TravelerForm from "./components/TravelerForm";
import DriverForm from "./components/DriverForm";
import ProviderForm from "./components/ProviderForm";
import OtpSend from "./components/OtpSend";
import OtpConfirm from "./components/OtpConfirm";
import GiftcardPage from "./pages/GiftcardPage";
import WebAuthnPanel from "./components/WebAuthnPanel";
import WebAuthnLogin from "./components/WebAuthnLogin";
import axios from "axios";

type Step = "A1"|"A2"|"A3"|"A4"|"A5"|"A6"|"DONE";

export default function App() {
  const [userId, setUserId] = useState<number|undefined>();
  const [role, setRole] = useState<string|undefined>();
  const [step, setStep] = useState<Step>("A1");
  const [authToken, setAuthToken] = useState<string|undefined>();
  const [showWallet, setShowWallet] = useState(false);

  if (authToken) {
    axios.defaults.headers.common["Authorization"] = `Bearer ${authToken}`;
  }

  return (
    <div className="min-h-full vip-gradient text-neutral-100 font-inter">
      <header className="max-w-5xl mx-auto px-4 pt-8 pb-4 flex items-center justify-between">
        <h1 className="text-2xl font-semibold">
          <span className="text-vipGold">VIP</span>Km Giftcards
        </h1>
        <div className="flex items-center gap-2">
          {step === "DONE" && userId && (
            <button className="btn btn-ghost" onClick={()=>setShowWallet(s=>!s)}>
              {showWallet ? "Cerrar Wallet" : "Abrir Wallet"}
            </button>
          )}
          <span className="step-badge">Anonymous. Secure. Luxe.</span>
        </div>
      </header>

      <main className="max-w-5xl mx-auto px-4 pb-16">
        <div className="vip-card p-6">
          {!showWallet && (
            <>
              {step === "A1" && (
                <RoleSelection
                  onCreated={(id, r) => { setUserId(id); setRole(r); setStep(r==="Rider" ? "A2" : r==="Driver" ? "A3" : "A4"); }}
                />
              )}
              {step === "A2" && userId && role==="Rider" && <TravelerForm userId={userId} onSaved={() => setStep("A5")} />}
              {step === "A3" && userId && role==="Driver" && <DriverForm userId={userId} onSaved={() => setStep("A5")} />}
              {step === "A4" && userId && role==="Provider" && <ProviderForm userId={userId} onSaved={() => setStep("A5")} />}
              {step === "A5" && userId && <OtpSend userId={userId} onSent={() => setStep("A6")} />}
              {step === "A6" && userId && <OtpConfirm userId={userId} onConfirmed={(token) => { setAuthToken(token); setStep("DONE"); }} />}
              {step === "DONE" && userId && (
                <>
                  <div role="status" aria-live="polite" className="mb-6">
                    <h2 className="text-xl font-semibold mb-2">Perfil activado</h2>
                    <p className="text-neutral-300">Tu experiencia VIP está lista. Wallet y WebAuthn disponibles.</p>
                  </div>
                  {/* Registro (panel previo) y Login (flujo real) */}
                  <WebAuthnPanel userId={userId} />
                  <WebAuthnLogin userId={userId} />
                </>
              )}
            </>
          )}
          {showWallet && userId && <GiftcardPage userId={userId} />}
        </div>
        <p className="text-neutral-400 text-sm mt-6">
          ¿Privacidad máxima? Alias + PIN/Palabra Secreta para confirmar viajes anónimos.
        </p>
      </main>
    </div>
  );
}