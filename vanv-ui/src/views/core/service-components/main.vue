<template>
  <div class="core-main flex-1">
    <div class="_main_nav_ mx-2 px-2 bg-white">主菜单</div>
  </div>
</template>

<script>
export default {};
</script>

<style lang="scss" scoped>
$nav-height: 50px;
.core-main {
  ._main_nav_ {
    height: $nav-height;
    line-height: $nav-height;
    background: #fff;
    min-width: 1130px;
  }
}
</style>