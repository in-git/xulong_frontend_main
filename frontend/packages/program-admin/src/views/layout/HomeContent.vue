<template>
  <div class="home-content flex flex-col h-100">
    <div class="content-header px-4 justify-between flex align-center">
      <div>顶部菜单栏</div>
      <div>
        <a-input placeholder="请输入内容进行搜索"></a-input>
      </div>
      <div>设置</div>
    </div>
    <div class="content-table flex-1 p-4">
      <div class="table-inner p-2">
        <RouterView/>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
.home-content {
  .content-header {
    height: 72px;
    background-color: $dark;
    color: white;
    border-top-right-radius: $radius-lg;
    border-top-left-radius: $radius-lg;
  }
  .content-table {
    background-color: #ddd;
    border-bottom-right-radius: $radius-lg;
    border-bottom-left-radius: $radius-lg;
  }
  .table-inner {
    background-color: white;
    height: 100%;
    border-radius: $radius-lg;
  }
  ::v-deep(.ant-input) {
    border-radius: 32px;
    width: 300px;
  }
}
</style>
