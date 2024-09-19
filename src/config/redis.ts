import IoreDis from "IoreDis";
const config = {
  PORT: 6379,
  HOST: "127.0.0.1",
  PASSWORD: "admin",
  DB: 0,
};

const redis = new IoreDis(config.PORT, config.HOST, {
  db: config.DB,
});
export { redis };
