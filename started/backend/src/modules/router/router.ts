import { redis } from "@/config/redis";
import { successHandler } from "@/config/response";
import { Router } from "express";

const router = Router();
const CANVAS_DATA = "CANVAS_DATA";

router.get("/getData", async (req, res) => {
  const data = await redis.get(CANVAS_DATA);
  successHandler(res, data);
});
router.post("/setData", async (req, res) => {
  const { data } = req.body;
  await redis.set(CANVAS_DATA, data);
  successHandler(res, data);
});

export default router;
