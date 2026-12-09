const HewanService = require('../services/hewan.service');

const sendError = (res, err) => {
  if (err.statusCode) {
    return res.status(err.statusCode).json({ success: false, message: err.message });
  }
  if (err.name && err.name.startsWith('SequelizeConnection')) {
    return res.status(503).json({
      success: false,
      message: 'Database tidak dapat diakses, pastikan MySQL berjalan',
    });
  }
  if (err.name === 'SequelizeValidationError' || err.name === 'SequelizeDatabaseError') {
    return res.status(400).json({ success: false, message: err.message });
  }
  console.error(err);
  return res.status(500).json({ success: false, message: 'Terjadi kesalahan pada server' });
};

exports.getMany = async (req, res) => {
  try {
    const data = await HewanService.getAll(req.query.search);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    sendError(res, err);
  }
};

exports.getOne = async (req, res) => {
  try {
    const data = await HewanService.getById(req.params.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    sendError(res, err);
  }
};

exports.create = async (req, res) => {
  try {
    const data = await HewanService.create(req.body);
    res.status(201).json({ success: true, message: 'Data berhasil ditambahkan!', data });
  } catch (err) {
    sendError(res, err);
  }
};

exports.update = async (req, res) => {
  try {
    const data = await HewanService.update(req.params.id, req.body);
    res.json({ success: true, message: 'Update berhasil', data });
  } catch (err) {
    sendError(res, err);
  }
};

exports.remove = async (req, res) => {
  try {
    const result = await HewanService.delete(req.params.id);
    res.json({ success: true, ...result });
  } catch (err) {
    sendError(res, err);
  }
};