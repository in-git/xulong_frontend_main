<template>
  <div class="flex pt-6 flex-wrap" :class="[`align-${align}`]">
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
    inline: {
      type: Boolean,
      default: () => true,
    },
  },
};
</script>

<style lang="scss" scoped>
</style>