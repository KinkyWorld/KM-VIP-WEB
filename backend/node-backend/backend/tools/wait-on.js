#!/usr/bin/env node
const http = require('http');

const port = process.env.PORT || 8080;
const host = process.env.HOST || '127.0.0.1';
const path = '/api/health';

const timeoutMs = 30_000;
const intervalMs = 500;
const started = Date.now();

function ping() {
  return new Promise((resolve) => {
    const req = http.get({ host, port, path, timeout: 2000 }, (res) => {
      res.resume();
      resolve(res.statusCode && res.statusCode < 500);
    });
    req.on('error', () => resolve(false));
    req.on('timeout', () => { req.destroy(); resolve(false); });
  });
}

(async () => {
  while (Date.now() - started < timeoutMs) {
    const ok = await ping();
    if (ok) return process.exit(0);
    await new Promise(r => setTimeout(r, intervalMs));
  }
  console.error('Timeout esperando al servidor en http://' + host + ':' + port + path);
  process.exit(1);
})();
