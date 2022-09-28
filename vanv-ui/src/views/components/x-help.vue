<template>
  <div class="x_help fixed ">
    <el-tooltip
      effect="dark"
      :content="tips"
      placement="top-start"
    >
      <i class="el-icon-question text-32 cursor-pointer"></i>
    </el-tooltip>
  </div>
</template>

<script>
export default {
  props: {
    /* 点击帮助跳转的链接 */
    link: String,
    /* 提示文本 */
    tips: {
      type: String,
      default: () => "本页帮助",
    },
  },
};
</script>

<style lang="scss" scoped>
.x_help {
  right: 100px;
  bottom: 100px;
}
</style>