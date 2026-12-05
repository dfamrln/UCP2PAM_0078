// Route yang tidak terdaftar
const notFound = (req, res) => {
  res.status(404).json({
    success: false,
    message: `Endpoint ${req.method} ${req.originalUrl} tidak ditemukan`,
  });
};

// Penangan error terakhir: semua error yang tidak tertangkap berakhir di sini
// eslint-disable-next-line no-unused-vars
const errorHandler = (err, req, res, next) => {
  // Body request bukan JSON yang valid
  if (err.type === 'entity.parse.failed') {
    return res.status(400).json({ success: false, message: 'Format JSON tidak valid' });
  }

  // Error validasi / unique dari Sequelize
  if (err.name === 'SequelizeValidationError' || err.name === 'SequelizeUniqueConstraintError') {
    return res.status(400).json({
      success: false,
      message: err.errors?.[0]?.message || 'Data tidak valid',
    });
  }

  // Database tidak bisa dihubungi
  if (err.name && err.name.startsWith('SequelizeConnection')) {
    return res.status(503).json({ success: false, message: 'Database tidak dapat diakses' });
  }

  const status = err.statusCode || 500;
  if (status === 500) console.error(err);
  res.status(status).json({
    success: false,
    message: status === 500 ? 'Terjadi kesalahan pada server' : err.message,
  });
};

module.exports = { notFound, errorHandler };
