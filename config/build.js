const fs = require('fs')

const path = "./config.json"
fs.readFile(path, 'utf8', (err, data) => {
  console.log(JSON.parse(data))
  fs.writeFile(path)
})

