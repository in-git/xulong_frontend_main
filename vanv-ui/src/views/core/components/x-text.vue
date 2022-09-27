<template>
  <div class="_text_" :style="comStyle" v-text="text"></div>
</template>

<script>
export default {
  props: {
    /* 宽度 */
    w: {
      type: [String, Number],
      default: () => 50,
    },
    /* 文本宽度 */
    text: {
      type: String,
    },
  },
  computed: {
    comStyle() {
      return {
        width: this.w + "px",
      };
    },
  },
};
</script>

<style lang="scss" scoped>
._text_ {
  overflow: hidden;
  text-overflow: ellipsis;
  display: inline-block;
  white-space: nowrap;
}
</style>