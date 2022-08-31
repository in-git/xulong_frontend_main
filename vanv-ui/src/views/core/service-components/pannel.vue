<template>
  <div class="core-pannel">
    <div class="_pannel_nav_ text-bold text-14 text-center bg-white">
      图形模板
    </div>
    <ul class="dropdown pt-4">
      <li v-for="(v, k) in list" :key="k" class="mb-2" @click="active = k">
        <div
          class="title flex justify-between py-1 px-2 align-center"
          :class="{ active: active == k }"
        >
          <div class="pl-4">
            <i class="fa text-white fa-asterisk"></i>
            <span class="ml-2" v-text="v.title"></span>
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

        <!-- 
          ***********
          下拉内容区域 
          ***********
          -->
        <div v-show="active == k" class="overflow-hidden">
          <ul class="static-image gr-4 px-4 py-5 flex swing-in-top-fwd">
            <li
              class="flex flex-col text-center flex-s"
              v-for="(item, k) in v.imageList"
              :key="k"
            >
              <div class="image-container text-center flex flex-s">
                <img
                  class="cursor-drag"
                  :src="item.src"
                  alt="rect"
                  draggable="false"
                />
              </div>
              <div v-text="item.desc"></div>
            </li>
          </ul>
        </div>
      </li>
    </ul>
  </div>
</template>

<script>
import svgList from "../data/svg";
export default {
  data() {
    return {
      active: 0,
      list: [
        {
          title: "静态模板",
          imageList: svgList /* svg列表 */,
        },
        {
          title: "动态模板",
          imageList: [],
        },
      ],
    };
  },
};
</script>

<style lang="scss" scoped>
$nav-height: 50px;
.core-pannel {
  min-width: 250px;
  background-color: white;
  border-radius: 5px;
}
.static-image {
  flex-wrap: wrap;
  li {
    width: 25%;
  }
  .image-container {
    width: 36px;
    height: 36px;
  }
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