// Lenguaje: TypeScript | Propósito: Cliente Axios base | Fecha: 11-09-2025
import axios from 'axios'
const baseURL = (import.meta as any).env.VITE_API_BASE_URL || 'http://localhost:8081'
export const api = axios.create({ baseURL: baseURL + '/api' })