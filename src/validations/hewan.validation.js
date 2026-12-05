const { body, param } = require('express-validator');

const STATUS = ['tersedia', 'terjual'];

// Validasi parameter :id pada URL (GET by id, PUT, DELETE)
exports.idParam = [
  param('id').isInt({ min: 1 }).withMessage('ID hewan harus berupa angka positif'),
];

// Validasi saat menambah hewan (semua field wajib kecuali tanggal_lahir & status)
exports.createHewan = [
  body('nama')
    .exists({ values: 'falsy' }).withMessage('Nama hewan wajib diisi')
    .bail()
    .isString().withMessage('Nama hewan harus berupa teks')
    .trim()
    .notEmpty().withMessage('Nama hewan wajib diisi')
    .isLength({ max: 100 }).withMessage('Nama hewan maksimal 100 karakter'),
  body('jenis')
    .exists({ values: 'falsy' }).withMessage('Jenis hewan wajib diisi')
    .bail()
    .isString().withMessage('Jenis hewan harus berupa teks')
    .trim()
    .notEmpty().withMessage('Jenis hewan wajib diisi')
    .isLength({ max: 50 }).withMessage('Jenis hewan maksimal 50 karakter'),
  body('harga')
    .exists({ values: 'null' }).withMessage('Harga wajib diisi')
    .bail()
    .isInt({ min: 1 }).withMessage('Harga harus berupa angka bulat lebih dari 0')
    .toInt(),
  body('tanggal_lahir')
    .optional({ values: 'null' })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal lahir salah (YYYY-MM-DD)'),
  body('status')
    .optional()
    .isIn(STATUS).withMessage('Status harus "tersedia" atau "terjual"'),
];

// Validasi saat mengubah hewan (semua field opsional, tapi kalau dikirim harus valid)
exports.updateHewan = [
  body('nama')
    .optional()
    .isString().withMessage('Nama hewan harus berupa teks')
    .trim()
    .notEmpty().withMessage('Nama hewan tidak boleh kosong')
    .isLength({ max: 100 }).withMessage('Nama hewan maksimal 100 karakter'),
  body('jenis')
    .optional()
    .isString().withMessage('Jenis hewan harus berupa teks')
    .trim()
    .notEmpty().withMessage('Jenis hewan tidak boleh kosong')
    .isLength({ max: 50 }).withMessage('Jenis hewan maksimal 50 karakter'),
  body('harga')
    .optional()
    .isInt({ min: 1 }).withMessage('Harga harus berupa angka bulat lebih dari 0')
    .toInt(),
  body('tanggal_lahir')
    .optional({ values: 'null' })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal lahir salah (YYYY-MM-DD)'),
  body('status')
    .optional()
    .isIn(STATUS).withMessage('Status harus "tersedia" atau "terjual"'),
];
