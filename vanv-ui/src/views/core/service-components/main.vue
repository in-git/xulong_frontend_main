<template>
  <div class="core-main flex-1 relative mx-2">
    <div class="_main_nav_ px-2 bg-white text-bold flex justify-between">
      <div class="flex flex-s">
        <i class="el-icon-set-up text-gray text-18 mr-1"> </i>
        <span class="text-14">旭龙模板制作中心</span>
      </div>

      <div class="action text-light">
        <ul class="flex">
          <li class="flex flex-s mr-8">
            <img src="../image/app.svg" alt="app" width="30" />
          </li>
          <li class="mr-2">
            <div>
              <el-dropdown>
                <span class="text-12 text-primary">
                  <span>模拟数据</span>
                  <i class="el-icon-arrow-down el-icon--right"></i>
                </span>
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item>模拟数据类型1</el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </div>
          </li>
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

    <!-- 主画板 -->
    <div class="main-board relative">
      <vue-draggable-resizable
        :parent="comStage.parent"
        :w="comStage.w"
        :h="comStage.h"
        className="parent-class"
        :resizable="comStage.resizable"
        :x="comStage.x"
        :y="comStage.y"
      >
        <!-- 图形列表 -->
        <vue-draggable-resizable
          :scale-ratio="stage.scale"
          :handles="v.handles"
          :w="v.width"
          :h="v.height"
          :draggable="v.draggable"
          :parent="true"
          :snap="true"
          :snap-tolerance="5"
          v-for="(v, k) in templateList"
          :key="k"
          :class="[
            'draggable-resizable',
            { active: v.active },
            `class-${v.class}`,
          ]"
          :x="v.x"
          :y="v.y"
          ref="items"
          :grid="v.grid"
          :min-height="v.minHeight"
          :min-width="v.minWidth"
          :lockAspectRatio="v.lockAspectRatio"
          :prevent-deactivation="false"
          v-show="v.show"
          :data-key="k"
          :z="v.z"
          :id="v.id"
          :maxHeight="v.maxHeight"
          :maxWidth="v.maxWidth"
          :scale="v.scale"
        ></vue-draggable-resizable>

        <div class="absolute config-width">{{ comStage.w }}px</div>
        <div class="absolute config-height flex align-center">
          <span>{{ comStage.h }}px</span>
        </div>
      </vue-draggable-resizable>
    </div>
    <board-tools />
  </div>
</template>

<script>
import boardTools from "./board-tools.vue";
import VueDraggableResizable from "./vue-draggable-resizable.vue";
import "../service-components/vue-draggable-resizable.css";
import { mapGetters } from "vuex";
export default {
  components: { boardTools, VueDraggableResizable },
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
      templateList: [],
    };
  },
  mounted() {
    console.log(this.stage);
  },
  computed: {
    ...mapGetters(["stage"]),
    comStage() {
      var { w, h, parent, resizable, x, y } = this.stage;
      x = (1000 - w) / 2;
      y = (window.innerHeight - h - 150) / 2;
      return {
        w,
        h,
        parent,
        resizable,
        x,
        y,
      };
    },
  },
};
</script>

<style lang="scss" scoped>
$nav-height: 50px;
.config-width {
  bottom: -30px;
  width: 100%;
  left: 0;
  color: #999;
  text-align: center;
}
.config-height {
  right: -30px;
  height: 100%;
  color: #999;
  top: 0;
  text-align: center;
  span {
    writing-mode: vertical-rl;
  }
}
.core-main {
  display: flex;
  flex-direction: column;
  height: 100%;
  ._main_nav_ {
    height: $nav-height;
    line-height: $nav-height;
    background: #fff;
    min-width: 1000px;
  }
  .main-board {
    height: calc(100% - 50px);
  }
}
.text-light {
  font-weight: normal;
}

.parent-class {
  border: 1px solid var(--primary);
  border-radius: 5px;
  background-color: #fff;
}
</style>