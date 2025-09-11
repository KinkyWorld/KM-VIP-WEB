const path = require('path');
const fs = require('fs');
const express = require('express');
const cors = require('cors');
const helmet = require('helmet');
const morgan = require('morgan');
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

const app = express();

// Middlewares
app.use(helmet());
app.use(cors());
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true }));
if (process.env.NODE_ENV !== 'production') {
    app.use(morgan('dev'));
}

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
    res.json({ status: 'ok', uptime: process.uptime(), env: process.env.NODE_ENV || 'development' });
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
} else {
    // Ejemplo de endpoint /api/items si no hay rutas propias
    const items = [
        { id: 1, name: 'Sample item 1' },
        { id: 2, name: 'Sample item 2' },
    ];
    app.get('/api/items', (req, res) => res.json(items));
}

// Servir frontend estático si existe ../frontend/build
const frontendBuild = path.join(__dirname, '..', 'frontend', 'build');
if (fs.existsSync(frontendBuild)) {
    app.use(express.static(frontendBuild));
    app.get('*', (req, res) => {
        res.sendFile(path.join(frontendBuild, 'index.html'));
    });
    console.log('Serving frontend from ../frontend/build');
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
    server = app.listen((parseInt(process.env.PORT, 10) || 4000), () => {
        console.log(`Server listening on port ${parseInt(process.env.PORT, 10) || 4000}`);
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