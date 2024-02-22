<template>
  <div
    class="flex pt-2 flex-wrap config-panel text-nowrap"
    :class="[`align-${align}`, !dense ? 'px-4' : 'px-0']"
  >
    <div
      v-text="title"
      class="_config_panel_title_"
      :class="[!inline ? 'w-100 pb-2' : 'flex-1', 'text-gray', 'text-left']"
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
    dense: {
      type: Boolean,
      default: false,
    },
  },
};
</script>

<style lang="scss" scoped>
.config-panel {
  min-height: 50px;
}
._config_panel_title_ {
  line-height: 25px;
  height: 25px;
}
</style>
