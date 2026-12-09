const { body, param, query } = require('express-validator');

const STATUS = ['tersedia', 'terjual'];
const MAX_HARGA = 2147483647; 

const tanggalLahirRule = () =>
  body('tanggal_lahir')
    .optional({ values: 'null' })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal lahir harus YYYY-MM-DD')
    .bail()
    .custom((value) => {
      if (new Date(value) > new Date()) {
        throw new Error('Tanggal lahir tidak boleh di masa depan');
      }
      return true;
    });

exports.idParam = [
  param('id').isInt({ min: 1 }).withMessage('ID hewan harus berupa angka'),
];

exports.search = [
  query('search')
    .optional()
    .trim()
    .isLength({ max: 100 })
    .withMessage('Kata kunci pencarian maksimal 100 karakter'),
];

exports.createHewan = [
  body('nama').trim().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .isInt({ min: 1, max: MAX_HARGA })
    .withMessage('Harga harus berupa angka bulat lebih dari 0')
    .toInt(),
  tanggalLahirRule(),
  body('status')
    .optional()
    .isIn(STATUS)
    .withMessage('Status harus tersedia atau terjual'),
];

exports.updateHewan = [
  body('nama').optional().trim().notEmpty().withMessage('Nama hewan tidak boleh kosong'),
  body('jenis').optional().trim().notEmpty().withMessage('Jenis hewan tidak boleh kosong'),
  body('harga')
    .optional()
    .isInt({ min: 1, max: MAX_HARGA })
    .withMessage('Harga harus berupa angka bulat lebih dari 0')
    .toInt(),
  tanggalLahirRule(),
  body('status')
    .optional()
    .isIn(STATUS)
    .withMessage('Status harus tersedia atau terjual'),
];