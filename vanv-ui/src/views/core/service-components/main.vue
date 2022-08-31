<template>
  <div class="core-main flex-1 relative">
    <div class="_main_nav_ mx-2 px-2 bg-white text-bold flex justify-between">
      <div>
        <el-dropdown>
          <span class="text-12 text-primary">
            <span>下拉菜单</span>
            <i class="el-icon-arrow-down el-icon--right"></i>
          </span>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item>模拟数据类型1</el-dropdown-item>
            <el-dropdown-item>模拟数据类型4</el-dropdown-item>
            <el-dropdown-item>模拟数据类型3</el-dropdown-item>
            <el-dropdown-item>模拟数据类型2</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
      <div><i class="el-icon-set-up text-blue"></i> 旭龙模板制作中心</div>
      <div class="action"></div>
    </div>
    <div class="main-board"></div>
    <board-tools />
  </div>
</template>

<script>
import boardTools from "./board-tools.vue";
export default {
  components: { boardTools },
};
</script>

<style lang="scss" scoped>
$nav-height: 50px;
.core-main {
  display: flex;
  flex-direction: column;
  ._main_nav_ {
    height: $nav-height;
    line-height: $nav-height;
    background: #fff;
    min-width: 1130px;
  }
  .main-board {
    height: calc(100% - 50px);
  }
}
</style>