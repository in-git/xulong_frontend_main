<template>
  <ul class="flex _slider_switch_ align-center">
    <li
      v-for="(item, k) in list"
      :key="k"
      class="py-2 cursor-pointer"
      :class="{ active: active.value === item.value }"
      @click="change(item)"
    >
      <div v-text="item.text" class="px-4 flex flex-s"></div>
    </li>
  </ul>
</template>

<script>
export default {
  props: {
    active: {},
    list: {
      type: Array,
      default: () => [],
    },
  },
  methods: {
    change(item) {
      this.$emit("update:active", item);
    },
  },
};
</script>

<style lang="scss" scoped>
$primary: #409eff;
li {
  flex: 1;
  text-align: center;
  border-top: 1px solid #eee;
  border-bottom: 1px solid #eee;
  &:first-child {
    border-top-left-radius: 10px;
    border-left: 1px solid #eee;
    border-bottom-left-radius: 10px;
  }
  &:last-child {
    border-top-right-radius: 10px;
    border-bottom-right-radius: 10px;
    border-right: 1px solid #eee;
  }
}
.active {
  background-color: $primary;
  color: white;
}
</style>