<template>
  <div class="core-pannel">
    <div class="_pannel_nav_ text-bold text-12 text-center bg-white">
      图形模板
    </div>
    <ul class="dropdown pt-4">
      <li v-for="(v, k) in comList" :key="k" class="mb-2" draggable="false">
        <div
          class="title flex justify-between px-2 align-center"
          @click="active = k"
        >
          <div class="pl-4">
            <i :class="v.icon"></i>
            <span class="ml-2" v-text="v.title"></span>
          </div>
          <div>
            <el-button
              :icon="!v.show ? 'el-icon-plus' : 'el-icon-minus'"
              type="text"
              circle
              @click="v.show = !v.show"
              act
            ></el-button>
          </div>
        </div>

        <!-- 
          ***********
          下拉内容区域 
          ***********
          -->
        <div v-show="v.show" class="overflow-hidden">
          <ul class="static-image gr-4 px-4 py-5 flex swing-in-top-fwd">
            <li
              class="flex flex-col text-center flex-s"
              v-for="item in v.imageList"
              :key="item.id"
              draggable="true"
              @click="selectItem(item, k)"
              @dragstart="dragstart(item)"
            >
              <div class="image-container text-center flex cursor-grab flex-s">
                <el-tooltip
                  class="item"
                  effect="dark"
                  :content="item.config.desc"
                  placement="top"
                >
                  <img
                    class="cursor-drag"
                    :src="item.src"
                    alt="rect"
                    draggable="false"
                  />
                </el-tooltip>
              </div>
            </li>
          </ul>
        </div>
      </li>
    </ul>
  </div>
</template>

<script>
/* SVG图形 */
import svgList from "../data/svg";
/* 静态图形 */
import staticImage from "../data/static";
/* 动态图形 */
import dynamicImage from "../data/dynamic";
import { uuid } from "in-func";
import { mapGetters } from "vuex";
import { add } from "../mixin/store";

export default {
  data() {
    return {
      active: 0,
      list: [
        {
          title: "静态模板",
          icon: "el-icon-menu",
          imageList: [...staticImage],
          show: true,
        },
        {
          title: "动态模板",
          icon: "el-icon-c-scale-to-original",
          imageList: [...dynamicImage],
          show: true,
        },
        {
          title: "文本属性",
          icon: "el-icon-film",
          imageList: [],
          show: true,
        },
      ],
    };
  },
  methods: {
    selectItem(v) {
      // const event = window.event;
      // event.dataTransfer.setData("shape", JSON.stringify(v));
      var { w: sw, h: sh } = this.stage;
      var { w, h } = v.config;
      console.log(v.config, "config");
      let x = sw / 2 - w / 2;
      let y = sh / 2 - h / 2;
      v.config.x = x;
      v.config.y = y;
      v.config.id = uuid();
      var config = JSON.parse(JSON.stringify(v.config));
      add.call(this, config);
    },
    dragstart(v) {
      v.config.id = uuid();
      event.dataTransfer.setData("shape", JSON.stringify(v));
    },
  },
  computed: {
    ...mapGetters(["config", "stage", "templateList"]),
    comList() {
      let res = this.list.filter((item) => {
        item.imageList = item.imageList.filter((el) => {
          // el.config = Object.assign(el.config, this.config);
          el.config = {...this.config , ...el.config, };
          console.log(el.config);
          return el;
        });
        return item;
      });
      return res;
    },
  },
};
</script>

<style lang="scss" scoped>
$nav-height: 50px;
.core-pannel {
  min-width: 250px;
  background-color: white;
  border-radius: 5px;
  width: 250px;
  user-select: none;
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
.el-divider__text {
  font-size: 12px;
  color: #999;
}
</style>
