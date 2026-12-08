const HewanService = require('../services/hewan.service');

const sendError = (res, err, fallback) =>
  res.status(err.status || fallback).json({ success: false, message: err.message });

exports.getMany = async (req, res) => {
  try {
    const data = await HewanService.getAll(req.query.search);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    sendError(res, err, 500);
  }
};

exports.getOne = async (req, res) => {
  try {
    const data = await HewanService.getById(req.params.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    sendError(res, err, 500);
  }
};

exports.create = async (req, res) => {
  try {
    const data = await HewanService.create(req.body);
    res.status(201).json({ success: true, message: 'Data berhasil ditambahkan!', data });
  } catch (err) {
    sendError(res, err, 400);
  }
};

exports.update = async (req, res) => {
  try {
    const data = await HewanService.update(req.params.id, req.body);
    res.json({ success: true, message: 'Update berhasil', data });
  } catch (err) {
    sendError(res, err, 400);
  }
};

exports.remove = async (req, res) => {
  try {
    const result = await HewanService.delete(req.params.id);
    res.json({ success: true, ...result });
  } catch (err) {
    sendError(res, err, 400);
  }
};