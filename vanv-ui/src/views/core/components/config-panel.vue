<template>
  <div class="flex pt-2 flex-wrap config-panel" :class="[`align-${align}`]">
    <div
      v-text="title"
      :class="[!inline ? 'w-100 pb-2' : 'flex-1', 'text-gray']"
    ></div>
    <div class="flex-2">
      <slot></slot>
    </div>
  </div>
</template>

<script>
export default {
  props: {
    title: {
      type: String,
    },
    /* 文本对齐 */
    align: {
      type: String,
      default: () => "center",
    },
    /* 是否折行 */
    inline: {
      type: Boolean,
      default: () => true,
    },
  },
};
</script>

<style lang="scss" scoped>
.config-panel{
  min-height: 50px;
  line-height: 50px;
}
</style>