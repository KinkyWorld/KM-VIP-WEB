const { Router } = require('express');

// Router principal de la API
const router = Router();

// Demo: items (en memoria)
let items = [
  { id: 1, name: 'Sample item 1' },
  { id: 2, name: 'Sample item 2' }
];

// Listar
router.get('/items', (req, res) => res.json(items));

// Obtener uno
router.get('/items/:id', (req, res) => {
  const id = Number(req.params.id);
  const item = items.find(i => i.id === id);
  if (!item) return res.status(404).json({ error: 'Not found' });
  res.json(item);
});

// Crear
router.post('/items', (req, res) => {
  const { name } = req.body || {};
  if (!name) return res.status(400).json({ error: 'name is required' });
  const id = items.length ? Math.max(...items.map(i => i.id)) + 1 : 1;
  const item = { id, name };
  items.push(item);
  res.status(201).json(item);
});

// Actualizar
router.put('/items/:id', (req, res) => {
  const id = Number(req.params.id);
  const idx = items.findIndex(i => i.id === id);
  if (idx === -1) return res.status(404).json({ error: 'Not found' });
  const { name } = req.body || {};
  if (!name) return res.status(400).json({ error: 'name is required' });
  items[idx] = { id, name };
  res.json(items[idx]);
});

// Borrar
router.delete('/items/:id', (req, res) => {
  const id = Number(req.params.id);
  const before = items.length;
  items = items.filter(i => i.id !== id);
  if (items.length === before) return res.status(404).json({ error: 'Not found' });
  res.status(204).send();
});

module.exports = router;
