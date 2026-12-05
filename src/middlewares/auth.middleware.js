const jwt = require('jsonwebtoken');

const authMiddleware = (req, res, next) => {
  const authHeader = req.headers.authorization;

  // Layer 1 (authentication): request wajib membawa token
  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return res.status(401).json({ success: false, message: 'Akses ditolak, token tidak ada' });
  }

  const token = authHeader.split(' ')[1];

  // Layer 2 (authorization): token harus asli dan belum kedaluwarsa
  try {
    const decoded = jwt.verify(token, process.env.JWT_SECRET);
    req.user = decoded;
    next();
  } catch (error) {
    const message =
      error.name === 'TokenExpiredError'
        ? 'Token sudah kedaluwarsa, silakan login ulang'
        : 'Token tidak valid';
    res.status(403).json({ success: false, message });
  }
};

module.exports = authMiddleware;
