const { db } = require('../models');
const { Op } = require('sequelize');

const FIELDS = ['nama', 'jenis', 'tanggal_lahir', 'harga', 'status'];

const pick = (payload) => {
  const result = {};
  FIELDS.forEach((key) => {
    if (payload[key] !== undefined) result[key] = payload[key];
  });
  return result;
};

class HewanService {
  static async create(payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await db.Hewan.create(pick(payload), { transaction: t });

      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async getAll(search) {
    const where = search
      ? { [Op.or]: [
          { nama: { [Op.like]: `%${search}%` } },
          { jenis: { [Op.like]: `%${search}%` } }
        ] }
      : {};

    return await db.Hewan.findAll({
      where,
      order: [['createdAt', 'DESC']]
    });
  }

  static async getById(id, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) {
      const error = new Error('Hewan tidak ditemukan');
      error.status = 404;
      throw error;
    }
    return hewan;
  }

  static async update(id, payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);

      const updatedHewan = await hewan.update(pick(payload), { transaction: t });

      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async delete(id) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      await hewan.destroy({ transaction: t });

      await t.commit();
      return { message: 'Data hewan berhasil dihapus' };
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }
}

module.exports = HewanService;