<template>
  <div class="core-pannel">
    <div class="_pannel_nav_ text-bold text-14 text-center">图形模板</div>
    <ul class="dropdown gt-2">
      <li v-for="(v, k) in list" :key="k" class="gb-3">
        <div
          class="title gx-2 flex justify-between py-5 align-center"
          :class="{ active: active == k }"
        >
          <div>
            <i class="fa text-white fa-asterisk"></i>
            <span class="ml-8" v-text="v.title"></span>
          </div>
          <div>
            <el-button
              :icon="active !== k ? 'el-icon-plus' : 'el-icon-minus'"
              type="text"
              circle
              @click="active = k"
              act
            ></el-button>
          </div>
        </div>
        <div v-if="active == k">
          <ul class="static-image gx-2 gt-2 flex">
            <li class="flex flex-col text-center" v-for="n in 3" :key="n">
              <div>
                <img
                  class="cursor-drag"
                  src="../image/rect.svg"
                  alt="rect"
                  draggable="false"
                />
              </div>
              <div>矩形</div>
            </li>
          </ul>
        </div>
      </li>
    </ul>
  </div>
</template>

<script>
export default {
  data() {
    return {
      active: 0,
      list: [
        {
          title: "静态模板",
        },
        {
          title: "静态模板",
        },
      ],
    };
  },
};
</script>

<style lang="scss" scoped>
$nav-height: 50px;
.core-pannel {
  width: 200px;
}
.static-image {
  justify-content: space-between;
}
._pannel_nav_ {
  height: $nav-height;
  line-height: $nav-height;
  box-shadow: 0px 4px 4px rgba(0, 0, 0, 0.03);
}
ul.dropdown {
  .title {
    $hh: 30px;
    line-height: $hh;
    background-color: #eee;
    border-radius: 5px;
    margin-bottom: 0;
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
}
</style>