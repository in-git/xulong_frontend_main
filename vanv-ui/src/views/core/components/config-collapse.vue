<template>
  <div class="_collapse_">
    <div
      class="_title_ flex justify-between px-4 align-center"
      @click="toggle"
    >
      <div>
        <i v-if="!!icon" :class="[icon,'mr-2']"></i>
        <span v-text="title"></span>
      </div>
      <div v-if="showIcon">
        <el-button
          :icon="!active ? 'el-icon-plus' : 'el-icon-minus'"
          type="text"
          circle
        ></el-button>
      </div>
    </div>
    <div v-if="active" class="mt-2">
      <!-- 内容区域 -->
      <slot></slot>
    </div>
  </div>
</template>

<script>
export default {
  props: {
    title: { type: String },
    /* 开关 */
    active: {
      type: Boolean,
      default: () => false,
    },
    /* 是否允许关闭 */
    showIcon: {
      type: Boolean,
      default: () => true,
    },
    icon: {
      type: String,
    },
  },
  methods: {
    toggle() {
      console.log("run");
      this.$emit("toggle");
    },
  },
};
</script>

<style lang="scss" scoped>
._collapse_ {
  ._title_ {
    $hh: 35px;
    height: $hh;
    line-height: $hh;
    background-color: #f8f8f8;
    border-top: 1px solid #eee;
    border-bottom: 1px solid #eee;
    // color: wheat;
  }
}

.active {
  background-color: #409eff;
  color: #fff;
  ::v-deep .el-icon-minus {
    color: white;
  }
  ::v-deep .el-icon-plus {
    color: white;
  }
}
</style>