import { successHandler } from "@/config/response"
import { Router } from "express"
import { configList } from "../config"
import fs from "fs"
import path from "path"
const router = Router()
// 读取 JSON 文件的函数
const getConfig = async (configList: { path: string; name: string }[]) => {
  const configData = await Promise.all(
    configList.map(async (config) => {
      const fullPath = path.join(process.cwd(), config.path)

      if (!fs.existsSync(fullPath)) return
      const data = await fs.promises.readFile(fullPath, "utf-8")

      const json = JSON.parse(data)
      json.name = config.name
      console.log(json)

      return json
    })
  )
  if (!configData) return null
  return configData?.map((config) => ({
    port: config.port,
    host: config.host,
    lang: config.lang,
    mode: config.mode,
    name: config.name,
  }))
}

router.get("/list", async (req, res) => {
  const result = await getConfig(configList)
  console.log(result)

  successHandler(res, result)
})
router.post("/setData", async (req, res) => {
  const { data } = req.body
  successHandler(res, data)
})

export default router
