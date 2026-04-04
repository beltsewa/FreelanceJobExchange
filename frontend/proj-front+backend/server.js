const express = require('express');
const { createProxyMiddleware } = require('http-proxy-middleware');
const path = require('path');

const app = express();
const PORT = 3000;

// Прокси для сервиса авторизации (порт 8080)
// Express стрипает префикс, pathRewrite восстанавливает его
app.use('/authentification', createProxyMiddleware({
    target: 'http://localhost:8080',
    changeOrigin: true,
    pathRewrite: { '^': '/authentification' },
    on: { error: (err, _req, res) => res.status(502).json({ error: 'Auth service недоступен' }) }
}));

app.use('/users', createProxyMiddleware({
    target: 'http://localhost:8080',
    changeOrigin: true,
    pathRewrite: { '^': '/users' },
    on: { error: (err, _req, res) => res.status(502).json({ error: 'Auth service недоступен' }) }
}));

app.use('/roles', createProxyMiddleware({
    target: 'http://localhost:8080',
    changeOrigin: true,
    pathRewrite: { '^': '/roles' },
    on: { error: (err, _req, res) => res.status(502).json({ error: 'Auth service недоступен' }) }
}));

// Прокси для сервиса задач (порт 8081)
app.use('/tasks', createProxyMiddleware({
    target: 'http://localhost:8081',
    changeOrigin: true,
    pathRewrite: { '^': '/tasks' },
    on: { error: (err, _req, res) => res.status(502).json({ error: 'Tasks service недоступен' }) }
}));

app.use('/responses', createProxyMiddleware({
    target: 'http://localhost:8081',
    changeOrigin: true,
    pathRewrite: { '^': '/responses' },
    on: { error: (err, _req, res) => res.status(502).json({ error: 'Tasks service недоступен' }) }
}));

app.use('/appeals', createProxyMiddleware({
    target: 'http://localhost:8081',
    changeOrigin: true,
    pathRewrite: { '^': '/appeals' },
    on: { error: (err, _req, res) => res.status(502).json({ error: 'Tasks service недоступен' }) }
}));

// Раздача статики фронтенда
app.use(express.static(path.join(__dirname, 'project')));

// Все остальные GET запросы → index
app.get('*', (_req, res) => {
    res.sendFile(path.join(__dirname, 'project', 'Glavnaya.html'));
});

app.listen(PORT, () => {
    console.log(`Сервер запущен: http://localhost:${PORT}`);
    console.log(`Фронт:   http://localhost:${PORT}/login/login.html`);
    console.log(`Auth API → http://localhost:8080`);
    console.log(`Tasks API → http://localhost:8081`);
});
