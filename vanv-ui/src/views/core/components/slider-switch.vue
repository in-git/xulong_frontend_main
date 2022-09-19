<template>
  <ul class="flex _slider_switch_ align-center">
    <li
      v-for="(item, k) in list"
      :key="k"
      class="cursor-pointer"
      :class="[{ active: active === item.value, mini }]"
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
    mini: {
      type: Boolean,
    },
  },
  methods: {
    change(item) {
      this.$emit("update:active", item.value);
    },
  },
};
</script>

<style lang="scss" scoped>
._slider_switch_ {
  $hh: 15px;
  // height: $hh;
  // line-height: $hh;
}
$primary: #409eff;
li {
  flex: 1;
  text-align: center;
  border-top: 1px solid #eee;
  border-bottom: 1px solid #eee;
  padding: 6px 0;
  &:first-child {
    border-top-left-radius: 5px;
    border-left: 1px solid #eee;
    border-bottom-left-radius: 5px;
  }
  &:last-child {
    border-top-right-radius: 5px;
    border-bottom-right-radius: 5px;
    border-right: 1px solid #eee;
  }
}
.active {
  background-color: $primary;
  color: white;
}
.mini {
  padding: 3px 0px;
}
</style>