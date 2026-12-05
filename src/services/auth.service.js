const { db } = require('../models');
const { Op } = require('sequelize');
const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');

class AuthService {
  static async register(data) {
    const t = await db.sequelize.transaction();

    try {
      const existingUser = await db.Account.findOne({
        where: {
          [Op.or]: [
            { email: data.email },
            { username: data.username }
          ]
        },
        transaction: t,
        lock: true 
      });

      if (existingUser) {
        const err = new Error(
          existingUser.email === data.email ? 'Email sudah digunakan' : 'Username sudah digunakan'
        );
        err.statusCode = 409;
        throw err;
      }

      const hashedPassword = await bcrypt.hash(data.password, 10);

      const user = await db.Account.create({
        username: data.username,
        email: data.email,
        password: hashedPassword
      }, { transaction: t });

      await t.commit();

      const userJson = user.toJSON();
      delete userJson.password;
      return userJson;

    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async login(email, password) {
    // Pesan sengaja disamakan agar tidak membocorkan email mana yang terdaftar
    const invalid = () => {
      const err = new Error('Email atau password salah');
      err.statusCode = 401;
      return err;
    };

    const user = await db.Account.findOne({ where: { email } });
    if (!user) throw invalid();

    const isMatch = await bcrypt.compare(password, user.password);
    if (!isMatch) throw invalid();

    // Buat Token JWT
    const token = jwt.sign(
      { id: user.id, username: user.username },
      process.env.JWT_SECRET,
      { expiresIn: '1d' }
    );

    return { token, user: { id: user.id, username: user.username } };
  }
}

module.exports = AuthService;