import { errorHandler, successHandler } from "@/config/response"
import { Router } from "express"
import { configList } from "../config"
import fs from "fs"
import path from "path"
import { exec } from "child_process"

const router = Router()
// 读取 JSON 文件的函数
const getConfig = async (configList: { path: string; name: string }[]) => {
  const configData = await Promise.all(
    configList.map(async (config) => {
      const fullPath = path.join(process.cwd(), config.path)
      const jsonFile = path.join(fullPath, "program.config.json")
      if (!fs.existsSync(jsonFile)) return
      const data = await fs.promises.readFile(jsonFile, "utf-8")

      const json = JSON.parse(data)
      json.name = config.name
      json.path = fullPath

      return json
    })
  )
  if (!configData) return null
  return configData
}

router.get("/list", async (req, res) => {
  const result = await getConfig(configList)
  successHandler(res, result)
})

router.post("/runCmd", async (req, res) => {
  const { cmd } = req.body
  console.log(cmd)
  exec(cmd, (error, stdout, stderr) => {
    if (error) {
      successHandler(res, error.message)
      return
    }
    if (stderr) {
      successHandler(res, stderr)
      return
    }
    successHandler(res, stdout)
  })
})

export default router
