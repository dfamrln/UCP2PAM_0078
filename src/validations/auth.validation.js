const { body } = require('express-validator');

exports.register = [
  body('username')
    .trim()
    .notEmpty().withMessage('Username wajib diisi')
    .isLength({ min: 3 }).withMessage('Username minimal 3 karakter')
    .custom((value) => {
      if (/\s/.test(value)) {
        throw new Error('Username tidak boleh mengandung spasi');
      }
      return true;
    }),
  body('email').isEmail().withMessage('Format email salah').normalizeEmail(),
  body('password').isLength({ min: 8 }).withMessage('Password minimal 8 karakter'),
];

// Login: email dinormalisasi dengan cara yang sama seperti saat register,
// supaya email yang tersimpan dan email yang dicari selalu cocok.
exports.login = [
  body('email')
    .trim()
    .notEmpty().withMessage('Email wajib diisi')
    .bail()
    .isEmail().withMessage('Format email salah')
    .normalizeEmail(),
  body('password').notEmpty().withMessage('Password wajib diisi'),
];
