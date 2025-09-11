const path = require('path');
const fs = require('fs');
const express = require('express');
const cors = require('cors');
const helmet = require('helmet');
const compression = require('compression');
const responseTime = require('response-time');
const rateLimit = require('express-rate-limit');
const pino = require('pino');
const pinoHttp = require('pino-http');
const dotenv = require('dotenv');

/**
 * server.js
 * Servidor Express básico, configurable por variables de entorno.
 *
 * - Lee .env si existe
 * - Conecta a MongoDB si process.env.MONGO_URI está presente
 * - Monta rutas desde ./routes si existen (para ser coherente con el resto del proyecto)
 * - Sirve frontend estático desde ../frontend/build si existe
 * - Manejo básico de errores y shutdown
 */

dotenv.config();

const PORT = parseInt(process.env.PORT, 10) || 4000;
const app = express();

// Logger JSON (pino). Pretty en dev si LOG_PRETTY=1
const logger = pino(process.env.LOG_PRETTY ? {
    level: process.env.LOG_LEVEL || 'info',
    transport: {
        target: 'pino-pretty',
        options: { colorize: true, singleLine: true }
    }
} : { level: process.env.LOG_LEVEL || 'info' });
app.use(pinoHttp({ logger }));

// Middlewares
// Si se despliega tras un proxy (NGINX/Heroku), permitir IP real
if (process.env.TRUST_PROXY) {
    app.set('trust proxy', parseInt(process.env.TRUST_PROXY, 10) || 1);
}
app.use(helmet());
// CORS por dominios (CORS_ORIGINS=dominio1,dominio2 o "*")
const corsOrigins = (process.env.CORS_ORIGINS || '*')
    .split(',')
    .map(s => s.trim())
    .filter(Boolean);
const allowAll = corsOrigins.includes('*');
app.use(cors({
    origin: (origin, cb) => {
        if (allowAll || !origin || corsOrigins.includes(origin)) return cb(null, true);
        return cb(new Error('Not allowed by CORS'));
    },
    credentials: true
}));
app.use(compression());
app.use(responseTime());
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true }));
// Rate limiting básico para /api (configurable por env)
const windowMs = parseInt(process.env.RATE_LIMIT_WINDOW_MS || '60000', 10);
const maxReq = parseInt(process.env.RATE_LIMIT_MAX || '100', 10);
app.use('/api', rateLimit({ windowMs, max: maxReq, standardHeaders: true, legacyHeaders: false }));

// Optional MongoDB connection (si existe MONGO_URI)
let mongoose;
async function tryConnectMongo() {
    const uri = process.env.MONGO_URI;
    if (!uri) return null;
    try {
        mongoose = require('mongoose');
        await mongoose.connect(uri, {
            useNewUrlParser: true,
            useUnifiedTopology: true,
        });
        console.log('MongoDB connected');
        return mongoose;
    } catch (err) {
        console.error('MongoDB connection error:', err.message || err);
        return null;
    }
}

// Rutas básicas
app.get('/api/health', (req, res) => {
    res.json({ status: 'ok', uptime: process.uptime(), env: process.env.NODE_ENV || 'development', time: new Date().toISOString() });
});

// Punto para montar rutas del proyecto si existe ./routes/index.js
const routesPath = path.join(__dirname, 'routes', 'index.js');
if (fs.existsSync(routesPath)) {
    try {
        const routesModule = require(routesPath);
        const routes = routesModule?.default ?? routesModule;
        if (typeof routes === 'function') {
            app.use('/api', routes);
            console.log('Mounted ./routes/index.js at /api');
        } else {
            console.warn('./routes/index.js found but does not export a function (router). Skipped mounting.');
        }
    } catch (err) {
        console.error('Error loading ./routes/index.js:', err.message || err);
    }
}

// Servir frontend estático si existe ../frontend/build
const frontendBuild = path.join(__dirname, '..', 'frontend', 'build');
if (fs.existsSync(frontendBuild)) {
    app.use(express.static(frontendBuild, {
        maxAge: '1y',
        immutable: true,
        etag: true,
        lastModified: true,
    }));
    app.get('*', (req, res) => {
        res.sendFile(path.join(frontendBuild, 'index.html'));
    });
    console.log('Serving frontend from ../frontend/build');
} else {
    // Fallback estático básico desde ./public si no hay frontend build
    const publicDir = path.join(__dirname, 'public');
    if (fs.existsSync(publicDir)) {
        app.use(express.static(publicDir, { etag: true, lastModified: true }));
        app.get('/', (req, res) => res.sendFile(path.join(publicDir, 'index.html')));
        console.log('Serving static fallback from ./public');
    }
}

// 404 handler
app.use(function (req, res) {
    res.status(404).json({ error: 'Not Found' });
});

// Error handler
app.use((err, req, res, next) => {
    console.error(err?.stack ?? err);
    res.status(err?.status ?? 500).json({ error: err?.message ?? 'Internal Server Error' });
});

// Start server (async to allow DB connect first)
let server;
async function start() {
    await tryConnectMongo();
    server = app.listen(PORT, () => {
    console.log(`Server listening on port ${PORT}`);
    });
}

start().catch((err) => {
    console.error('Failed to start server:', err?.message ?? err);
    process.exit(1);
});

// Graceful shutdown
function shutDown() {
    console.log('Received kill signal, shutting down gracefully');
    if (server) {
        server.close(() => {
            console.log('Closed out remaining connections');
            if (mongoose?.connection) {
                mongoose.connection.close(false, () => {
                    console.log('MongoDB connection closed');
                    process.exit(0);
                });
            } else {
                process.exit(0);
            }
        });

        // Force close after 10s
        setTimeout(() => {
            console.error('Forcing server shutdown');
            process.exit(1);
        }, 10000);
    } else {
        process.exit(0);
    }
}

process.on('SIGTERM', shutDown);
process.on('SIGINT', shutDown);

module.exports = app;