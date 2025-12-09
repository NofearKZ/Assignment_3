// index.js — Node.js + Express + PostgreSQL (camelCase output)
require('dotenv').config();
const express = require('express');
const bodyParser = require('body-parser');
const cors = require('cors');
const path = require('path');
const { Pool } = require('pg');

const app = express();

// middlewares
app.use(cors());
app.use(bodyParser.json());

// serve static frontend (если есть public/index.html)
app.use(express.static(path.join(__dirname, 'public')));
app.get('/', (req, res) => res.sendFile(path.join(__dirname, 'public', 'index.html')));

// конфиг пула (из .env или дефолт)
const pool = new Pool({
    connectionString: process.env.DATABASE_URL || undefined,
    host: process.env.PGHOST || 'localhost',
    user: process.env.PGUSER || 'postgres',
    password: process.env.PGPASSWORD || '',
    database: process.env.PGDATABASE || 'appdb',
    port: process.env.PGPORT ? parseInt(process.env.PGPORT) : 5432,
    ssl: process.env.PGSSLMODE === 'require' ? { rejectUnauthorized: false } : false
});

function handleError(res, err) {
    console.error(err);
    return res.status(500).json({ error: err.message || 'Server error' });
}

/* GET /items — все сообщения (camelCase) */
app.get('/items', async (req, res) => {
    try {
        const sql = `
      SELECT id,
             sender_id  AS "senderId",
             recipient_id AS "recipientId",
             content,
             created_at AS "createdAt",
             is_read AS "isRead"
      FROM messages
      ORDER BY created_at DESC
    `;
        const r = await pool.query(sql);
        res.json(r.rows);
    } catch (err) { handleError(res, err); }
});

/* GET /items/:id */
app.get('/items/:id', async (req, res) => {
    const id = req.params.id;
    try {
        const sql = `
      SELECT id,
             sender_id  AS "senderId",
             recipient_id AS "recipientId",
             content,
             created_at AS "createdAt",
             is_read AS "isRead"
      FROM messages WHERE id = $1
    `;
        const r = await pool.query(sql, [id]);
        if (r.rowCount === 0) return res.status(404).json({ error: 'Not found' });
        res.json(r.rows[0]);
    } catch (err) { handleError(res, err); }
});

/* POST /items — создать сообщение */
app.post('/items', async (req, res) => {
    try {
        const { senderId, recipientId, content, createdAt, isRead } = req.body;
        if (!senderId || !recipientId || !content) return res.status(400).json({ error: 'senderId, recipientId and content are required' });

        const sql = `
      INSERT INTO messages (sender_id, recipient_id, content, created_at, is_read)
      VALUES ($1, $2, $3, COALESCE($4, NOW()), COALESCE($5, FALSE))
      RETURNING id,
                sender_id  AS "senderId",
                recipient_id AS "recipientId",
                content,
                created_at AS "createdAt",
                is_read AS "isRead"
    `;
        const params = [senderId, recipientId, content, createdAt || null, typeof isRead === 'boolean' ? isRead : null];
        const r = await pool.query(sql, params);
        res.status(201).json(r.rows[0]);
    } catch (err) { handleError(res, err); }
});

/* PUT /items/:id — обновить */
app.put('/items/:id', async (req, res) => {
    const id = req.params.id;
    try {
        const { senderId, recipientId, content, createdAt, isRead } = req.body;
        const sql = `
      UPDATE messages SET
        sender_id = COALESCE($1, sender_id),
        recipient_id = COALESCE($2, recipient_id),
        content = COALESCE($3, content),
        created_at = COALESCE($4, created_at),
        is_read = COALESCE($5, is_read)
      WHERE id = $6
      RETURNING id,
                sender_id  AS "senderId",
                recipient_id AS "recipientId",
                content,
                created_at AS "createdAt",
                is_read AS "isRead"
    `;
        const params = [senderId || null, recipientId || null, content || null, createdAt || null, (typeof isRead === 'boolean' ? isRead : null), id];
        const r = await pool.query(sql, params);
        if (r.rowCount === 0) return res.status(404).json({ error: 'Not found' });
        res.json(r.rows[0]);
    } catch (err) { handleError(res, err); }
});

/* DELETE /items/:id */
app.delete('/items/:id', async (req, res) => {
    try {
        const r = await pool.query('DELETE FROM messages WHERE id = $1 RETURNING id', [req.params.id]);
        if (r.rowCount === 0) return res.status(404).json({ error: 'Not found' });
        res.json({ success: true, id: r.rows[0].id });
    } catch (err) { handleError(res, err); }
});

/* START */
const PORT = process.env.PORT || 3000;
app.listen(PORT, () => console.log(`Server started on ${PORT}`));
