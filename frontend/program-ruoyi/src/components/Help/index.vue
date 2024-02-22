<template>
  <div class="x_help fixed" :style="comStyle">
    <el-tooltip effect="dark" :content="tips" placement="top-start">
      <a class="el-icon-question text-32 cursor-pointer" :href="link" target="_blank"></a>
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
    right: {
      type: [String, Number],
      default: () => 100,
    },
    bottom: {
      type: [String, Number],
      default: () => 100,
    },
  },
  computed: {
    comStyle() {
      var { bottom, right } = this;
      return {
        right: right + "px",
        bottom: bottom + "px",
      };
    },
  },
};
</script>
<style lang="scss" scoped>
.x_help{
  z-index: 200;
}
</style>
