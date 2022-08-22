<template>
  <div class="px-3 py-2 __item__" :style="comStyle">
    <div class="__title__ text-muted">
      <slot name="title"></slot>
    </div>
    <div class="__content__">
      <slot></slot>
    </div>
  </div>
</template>

<script>
export default {
  props: {
    inline: {
      type: Boolean,
      default: false,
    },
  },
  computed: {
    comStyle() {
      return {
        display: this.inline ? "block" : "flex ",
      };
    },
  },
};
</script>

<style lang="scss" scoped>
.__item__ {
  display: flex;
  justify-content: center;
}
.__title__ {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-basis: 80px;
}
.__content__ {
  flex: 1;
}
</style>