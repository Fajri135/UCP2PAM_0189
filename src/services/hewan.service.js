const { Op } = require('sequelize');
const { db } = require('../models');

const ALLOWED_FIELDS = ['nama', 'jenis', 'tanggal_lahir', 'harga', 'status'];

const pickAllowed = (payload = {}) =>
  ALLOWED_FIELDS.reduce((result, key) => {
    if (payload[key] !== undefined) result[key] = payload[key];
    return result;
  }, {});

class NotFoundError extends Error {
  constructor(message) {
    super(message);
    this.statusCode = 404;
  }
}

class HewanService {
  static async create(payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await db.Hewan.create(pickAllowed(payload), { transaction: t });

      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async getAll(search) {
    const where = {};
    if (search) {
      const keyword = `%${search}%`;
      where[Op.or] = [
        { nama: { [Op.like]: keyword } },
        { jenis: { [Op.like]: keyword } },
        { status: { [Op.like]: keyword } },
      ];
    }

    return await db.Hewan.findAll({
      where,
      order: [['createdAt', 'DESC'], ['id', 'DESC']],
    });
  }

  static async getById(id, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) throw new NotFoundError('Hewan tidak ditemukan');
    return hewan;
  }

  static async update(id, payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);

      const updatedHewan = await hewan.update(pickAllowed(payload), { transaction: t });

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