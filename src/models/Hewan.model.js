const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const Hewan = sequelize.define('Hewan', {
  id: {
    type: DataTypes.INTEGER,
    autoIncrement: true,
    primaryKey: true
  },
  nama: {
    type: DataTypes.STRING,
    allowNull: false
  },
  jenis: {
    type: DataTypes.STRING,
    allowNull: false
  },
  tanggal_lahir: {
  type: DataTypes.DATEONLY,
  allowNull: true,
  validate: {
    tidakMelebihiHariIni(value) {
      if (value && new Date(value) > new Date()) {
        throw new Error('Tanggal lahir tidak boleh melebihi hari ini');
      }
    }
  }
},
  harga: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  status: {
    type: DataTypes.ENUM('tersedia', 'terjual'),
    defaultValue: 'tersedia'
  }
});

module.exports = Hewan;