# Lenguaje: Dockerfile | Propósito: Ejecutar backend Node | Fecha: 11-09-2025
FROM node:20
WORKDIR /app
COPY package*.json* . 2>/dev/null || true
RUN npm ci || npm i
COPY . .
EXPOSE 8080
CMD ["node","server.js"]