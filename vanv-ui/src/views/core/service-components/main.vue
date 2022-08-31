<template>
  <div class="core-main flex-1 relative">
    <div class="_main_nav_ mx-2 px-2 bg-white text-bold flex justify-between">
      <div>
        <el-dropdown>
          <span class="text-12 text-primary">
            <span>模拟数据</span>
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
      <div class="flex flex-s">
        <i class="el-icon-set-up text-gray text-14 mr-1">
          </i> 旭龙模板制作中心
      </div>
      <div class="action text-light">
        <ul class="flex">
          <li class="mr-2" v-for="(v, k) in actionList" :key="k">
            <el-button type="text">
              <span v-text="v.text" class="text-12 text-gray"></span>
              <i :class="v.icon" class="text-gray"></i>
            </el-button>
          </li>
          <li>
            <el-button type="primary" size="mini">预览</el-button>
          </li>
        </ul>
      </div>
    </div>
    <div class="main-board"></div>
    <board-tools />
  </div>
</template>

<script>
import boardTools from "./board-tools.vue";
export default {
  components: { boardTools },
  data() {
    return {
      actionList: [
        {
          text: "导出模板",
          icon: "el-icon-download",
        },
        {
          text: "导出图片",
          icon: "el-icon-picture",
        },
      ],
    };
  },
};
</script>

<style lang="scss" scoped>
$nav-height: 50px;
.core-main {
  display: flex;
  flex-direction: column;
  height: 100%;
  ._main_nav_ {
    height: $nav-height;
    line-height: $nav-height;
    background: #fff;
    min-width: 1130px;
  }
  .main-board {
    height: 100%;
  }
}
.text-light {
  font-weight: normal;
}
</style>