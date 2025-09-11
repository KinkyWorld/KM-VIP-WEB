import React from 'react';

type VerificationFormValues = {
  code: string;
};

interface VerificationFormProps {
  onSubmit: (values: VerificationFormValues) => void;
}

export const VerificationForm: React.FC<VerificationFormProps> = ({ onSubmit }) => {
  const [code, setCode] = React.useState('');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSubmit({ code });
  };

  return (
    <form onSubmit={handleSubmit} className="card" style={{ maxWidth: 400, margin: '2rem auto' }}>
      <h2>Verificación</h2>
      <div className="field mt-4">
        <label className="label" htmlFor="code">Código de verificación</label>
        <input
          id="code"
          className="input"
          type="text"
          placeholder="Ingresa tu código"
          value={code}
          onChange={e => setCode(e.target.value)}
        />
        <div className="help">Introduce el código que recibiste por correo.</div>
      </div>
      <button className="btn mt-4" type="submit">Verificar</button>
    </form>
  );
};