const { body } = require('express-validator');

exports.hewan = [
  body('nama').trim().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga').isInt({ gt: 0 }).withMessage('Harga harus angka bulat lebih dari 0'),
  body('tanggal_lahir')
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual'])
    .withMessage('Status harus tersedia atau terjual'),
];