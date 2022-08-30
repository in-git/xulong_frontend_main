<template>
  <div class="core-pannel">
    <div class="_pannel_nav_ text-bold text-14 text-center">图形模板</div>
    <ul class="dropdown">
      <li>
        <div class="title gx-2 flex justify-between py-5 align-center">
          <div>
            <i class="fa text-white fa-asterisk"></i>
            <span class="ml-8">静态模板</span>
          </div>
          <div>
            <el-button icon="el-icon-plus" type="text" circle></el-button>
          </div>
        </div>
        <div>
          <ul class="static-image gx-2 gt-2">
            <li>
              <div>巨型</div>
            </li>
          </ul>
        </div>
      </li>
    </ul>
  </div>
</template>

<script>
export default {};
</script>

<style lang="scss" scoped>
$nav-height: 50px;
.core-pannel {
  width: 200px;
}
._pannel_nav_ {
  height: $nav-height;
  line-height: $nav-height;
}
ul.dropdown {
  .title {
    $hh: 30px;
    line-height: $hh;
    background-color: #eee;
    border-radius: var(--border-raduis);
    margin-bottom: 0;
  }
}
</style>