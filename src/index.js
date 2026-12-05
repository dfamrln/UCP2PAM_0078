require('dotenv').config();
const express = require('express');
const { connectDB, db } = require('./models');
const routes = require('./routes/v1');
const { notFound, errorHandler } = require('./middlewares/error.middleware');

const app = express();
app.use(express.json());

app.get('/health', async (req, res) => {
  try {
    await db.sequelize.authenticate();

    res.status(200).json({
      status: 'UP',
      message: 'Server and Database are running smoothly',
      timestamp: new Date().toISOString(),
      database: 'Connected'
    });
  } catch (error) {
    res.status(503).json({
      status: 'DOWN',
      message: 'Database connection failed',
      timestamp: new Date().toISOString(),
      error: error.message
    });
  }
});

app.use('/api/v1', routes);

// Harus dipasang paling akhir, setelah semua route
app.use(notFound);
app.use(errorHandler);

connectDB();

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
  console.log(`Server running on port ${PORT}`);
});
