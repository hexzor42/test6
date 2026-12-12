const express = require('express');
const { authRequired } = require('../auth');
const { userById, publicUser, searchUsers, updateProfile } = require('../db');
const multer = require('multer');
const path = require('path');

const router = express.Router();

router.use(authRequired);

// GET /api/users/search?q=foo
router.get('/users/search', (req, res) => {
  const q = (req.query.q || '').trim();
  if (!q) return res.json([]);
  const like = `%${q}%`;
  const rows = searchUsers.all(req.userId, like, like);
  const online = new Set(req.app.locals.onlineUsers.keys());
  res.json(rows.map((r) => publicUser({ ...r, display_name: r.display_name }, online)));
});

// GET /api/users/:id
router.get('/users/:id', (req, res) => {
  const u = userById.get(Number(req.params.id));
  if (!u) return res.status(404).json({ error: 'Not found' });
  res.json(publicUser(u, new Set(req.app.locals.onlineUsers.keys())));
});

// PUT /api/users/me  { displayName, lastName, middleName, bio, url, avatarUrl }
router.put('/users/me', (req, res) => {
  const u = userById.get(req.userId);
  const { displayName, lastName, middleName, bio, url, avatarUrl } = req.body || {};
  updateProfile.run(
    displayName || u.display_name,
    avatarUrl !== undefined ? avatarUrl : u.avatar_url,
    lastName !== undefined ? lastName : u.last_name,
    middleName !== undefined ? middleName : u.middle_name,
    bio !== undefined ? bio : u.bio,
    url !== undefined ? url : u.url,
    req.userId
  );
  res.json(publicUser(userById.get(req.userId)));
});

module.exports = router;
