const express = require("express");
const app = express();
const port = 3000;
const path = require("path");
const upload = require("./upload")
var bodyParser = require("body-parser");
app.use(bodyParser.urlencoded({ extended: false }));

// parse application/json
app.use(bodyParser.json());

app.post("/login", (req, res) => {
  res.send({
    data: true,
  });
});

app.get("/restart", (req, res) => {
  res.send({
    data: true,
  });
});

app.post("/update", (req, res) => {
  console.log(req.body);
  res.send({
    data: true,
  });
});

app.get("/test", (req, res) => {
  res.send({
    data: true,
  });
});

app.post(
  "/update",
  upload.single("file"),
  function (req, res, next) {
    res.send({
      data: true,
    });
  }
);
app.use(express.static(path.join(__dirname, "public")));

app.listen(port, () => {
  console.log(`Example app listening on port ${port}`);
});
