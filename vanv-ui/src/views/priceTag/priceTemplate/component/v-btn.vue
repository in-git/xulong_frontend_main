<template>
  <div @click="onClick" :class="{ active }" class="x-btn">
    <slot></slot>
  </div>
</template>

<script>
export default {
  name: "v-btn",
  methods: {
    onClick() {
      this.$emit("click");
    },
  },
  props: {
    active: {
      type: Boolean,
      default: false,
    },
  },
};
</script>
<style lang="scss" scoped>
.x-btn {
  display: inline-block;
  cursor: pointer;
  font-weight: bold;
  padding-bottom: 5px;
  font-size: 12px;
}
.active {
  color: var(--primary);
  border-bottom: 1px solid var(--primary);
}
</style>

