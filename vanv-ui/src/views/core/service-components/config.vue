<template>
  <div class="core-config">
    <div class="_config_nav_ flex justify-between">
      <div
        v-for="(v, k) in navList"
        :key="k"
        v-text="v"
        class="text-nowrap cursor-pointer flex-1 text-center g-1"
        :class="{ active: k == active }"
        @click="active = k"
      ></div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      navList: ["图形模板", "属性配置", "图层属性"],
      active: 0,
    };
  },
};
</script>

<style lang="scss" scoped>
$nav-height: 50px;
.core-config {
  width: 300px;
  min-width: 300px;
  background-color: white;
}
._config_nav_ {
  height: $nav-height;
  line-height: $nav-height;
  box-shadow: 0px 4px 4px #00000008;
  .active {
    color: var(--primary) !important;
    border-bottom: 2px solid var(--primary) !important;
  }
}
</style>