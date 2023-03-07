<template>
  <div class="fixed _drag_" :style="comStyle">
    <slot></slot>
  </div>
</template>

<script>
export default {
  props: {
    x: {
      type: [Number, String],
    },
    y: {
      type: [Number, String],
    },
  },
  computed: {
    comStyle() {
      let { x, y } = this;
      return {
        left: x + "px",
        top: y + "px",
      };
    },
  },
};
</script>

<style scoped>
._drag_ {
  z-index: 100;
}
</style>