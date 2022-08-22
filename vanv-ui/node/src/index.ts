import app from './init'
import router from './routes/root'
app.use('/', router)
const port: number = Number(process.env.PORT || 5000)
app.listen(port, () => console.info(`服务运行于端口：${port}`))
