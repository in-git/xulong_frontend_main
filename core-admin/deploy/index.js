const express = require("express");
const { exec } = require("child_process");
const app = express();
const port = 3000;

app.listen(port, () => {
  console.log(`服务器运行在 http://localhost:${port}`);
});
