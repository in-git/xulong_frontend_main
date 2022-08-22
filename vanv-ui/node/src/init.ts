import express, { Application } from 'express'
const app: Application = express()
import bodyParser from 'body-parser'
app.use(express.urlencoded({ extended: true }))
app.use(
  bodyParser.urlencoded({
    extended: true
  })
)
app.use(bodyParser.json({ limit: '5000mb' }))
app.use(bodyParser.urlencoded({ limit: '5000mb', extended: true }))
app.use(bodyParser.json())
app.all('*', function(req, res, next) {
  // 设置允许跨域的域名，*代表允许任意域名跨域
  res.header('Access-Control-Allow-Origin', '*')
  // 允许的header类型
  res.header('Access-Control-Allow-Headers', 'content-type')
  // 跨域允许的请求方式
  res.header('Access-Control-Allow-Methods', 'DELETE,PUT,POST,GET,OPTIONS')
  // eslint-disable-next-line eqeqeq
  if (req.method.toLowerCase() == 'options') {
    res.send(200)
  } else next()
})

export default app
