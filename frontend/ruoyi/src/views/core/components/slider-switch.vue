<template>
  <ul class="flex _slider_switch_ align-center w-100">
    <li
      v-for="(item, k) in list"
      :key="k"
      class="cursor-pointer text-nowrap"
      :class="[{ active: active === item.value, mini }]"
      @click="change(item)"
    >
      <div v-text="t[item.text]" class="flex flex-s"></div>
    </li>
  </ul>
</template>

<script>
export default {
  props: {
    /* 激活的颜色 */
    active: {},
    /*
    列表
    {
      text:"文本",
      value:"值类型"
    }
    */
    list: {
      type: Array,
      default: () => [],
    },
    /* 是否mini模式 */
    mini: {
      type: Boolean,
    },
  },
  data() {
    return {
      t: null,
    };
  },
  methods: {
    change(item) {
      this.$emit("update:active", item.value);
    },
  },
  created() {
    this.t = this.$t("公共模块");
  },
};
</script>

<style lang="scss" scoped>
._slider_switch_ {
  $hh: 15px;
  // height: $hh;
  // line-height: $hh;
  min-width: 80px;
}
$primary: #409eff;
li {
  flex: 1;
  height: 25px;
  line-height: 25px;
  text-align: center;
  border-top: 1px solid #eee;
  border-bottom: 1px solid #eee;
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
  width: fit-content;
}
</style>
