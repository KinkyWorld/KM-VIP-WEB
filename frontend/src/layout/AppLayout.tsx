// Lenguaje: TSX | Propósito: Topbar + navegación | Fecha: 11-09-2025
import { Link, Outlet } from 'react-router-dom'

export default function AppLayout(){
  return (
    <div>
      <header className="topbar">
        <div className="brand"><Link to="/">KM VIP</Link></div>
        <nav>
          <Link to="/redeem">Canjear</Link>
          <Link to="/provider">Soy Provider</Link>
          <Link to="/profile">Perfil</Link>
          <Link to="/admin">Admin</Link>
        </nav>
        <div className="actions">
          <Link className="login" to="/login">Login</Link>
        </div>
      </header>
      <main className="container"><Outlet/></main>
    </div>
  )
}