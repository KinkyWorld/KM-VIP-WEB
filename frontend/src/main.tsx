import React from 'react'
import { createRoot } from 'react-dom/client'
import RootRouter from './ui/router'
import './ui/index.css'

createRoot(document.getElementById('root')!).render(<RootRouter />)