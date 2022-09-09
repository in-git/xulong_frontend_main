<template>
  <div class="_collapse_">
    <div class="_title_ flex justify-between px-2 align-center"  @click="active = !active">
      <div v-text="title"></div>
      <div>
        <el-button
          :icon="!active ? 'el-icon-plus' : 'el-icon-minus'"
          type="text"
          circle
         
          act
        ></el-button>
      </div>
    </div>
    <div v-if="active" class="mt-2 px-1">
      <!-- 内容区域 -->
      <slot></slot>
    </div>
  </div>
</template>

<script>
export default {
  props: {
    title: { type: String },
  },
  data() {
    return {
      active: false,
    };
  },
};
</script>

<style lang="scss" scoped>
._collapse_ {
  ._title_ {
    background-color: #eee;
    border-radius: 5px;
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