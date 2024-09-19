import { successHandler } from "@/config/response"
import { Router } from "express"

const router = Router()

router.get("/getData", async (req, res) => {
  const data = {}
  successHandler(res, data)
})
router.post("/setData", async (req, res) => {
  const { data } = req.body
  successHandler(res, data)
})

export default router
