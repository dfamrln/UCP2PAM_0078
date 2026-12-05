const HewanService = require('../services/hewan.service');

// Hanya field ini yang boleh diisi dari request (id, createdAt, dll. diabaikan)
const FIELDS = ['nama', 'jenis', 'tanggal_lahir', 'harga', 'status'];
const pickFields = (body) =>
  FIELDS.reduce((acc, key) => {
    if (body[key] !== undefined) acc[key] = body[key];
    return acc;
  }, {});

exports.getMany = async (req, res, next) => {
  try {
    const data = await HewanService.getAll();
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    next(err);
  }
};

exports.getOne = async (req, res, next) => {
  try {
    const data = await HewanService.getById(req.params.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    next(err);
  }
};

exports.create = async (req, res, next) => {
  try {
    const data = await HewanService.create(pickFields(req.body));
    res.status(201).json({ success: true, message: 'Data berhasil ditambahkan!', data });
  } catch (err) {
    next(err);
  }
};

exports.update = async (req, res, next) => {
  try {
    const payload = pickFields(req.body);
    if (Object.keys(payload).length === 0) {
      return res.status(400).json({ success: false, message: 'Tidak ada data yang diubah' });
    }
    const data = await HewanService.update(req.params.id, payload);
    res.json({ success: true, message: 'Update berhasil', data });
  } catch (err) {
    next(err);
  }
};

exports.remove = async (req, res, next) => {
  try {
    const result = await HewanService.delete(req.params.id);
    res.json({ success: true, ...result });
  } catch (err) {
    next(err);
  }
};
