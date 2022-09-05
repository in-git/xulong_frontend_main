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
    <div
      class="main-board relative"
      :class="[{ 'cursor-grab': stage.draggable }]"
      @contextmenu.prevent.stop="stageContenxtmenu"
      @mousedown="stageMousedown"
    >
      <div
        ref="stage"
        class="w-100 h-100 stage-container"
        @drop="stageDrop"
        @dragover.prevent="() => false"
        :style="comStageStyle"
      >
        <!-- 图形列表 -->
        <vue-draggable-resizable
          @dragover="cancelEvent"
          :parent="stage.parent"
          @contextmenu.stop.prevent="() => false"
          :w="stage.w"
          :h="stage.h"
          className="stage-class"
          :resizable="stage.resizable"
          :x="stage.x"
          :y="stage.y"
          :draggable="stage.draggable"
          :scale-ratio="stage.scale"
          :snap="true"
          :snap-tolerance="5"
          :prevent-deactivation="false"
          :onDrag="stageDrag"
          :style="{
            width: stage.w + 'px',
            height: stage.h + 'px',
          }"
        >
          <!-- 子列表 -->
          <vue-draggable-resizable
            v-for="(item, key) in templateList"
            :key="key"
            :id="item.id"
            :parent="item.parent"
            :w="item.w"
            :h="item.h"
            :scaleRatio="stage.scale"
            :draggable="item.draggable && !stage.draggable"
            className="subitem-class"
            classNameActive="subitem-active"
            :x="item.x"
            :y="item.y"
            :grid="item.grid"
            :z="item.z"
            :axis="item.axis"
            :lockAspectRatio="item.lockAspectRatio"
            :resizable="item.resizable"
            :snap="item.snap"
            :snap-tolerance="item.snapTolerance"
            :disableUserSelect="item.disableUserSelect"
            :prevent-deactivation="item.preventDeactivation"
            :onResizeStart="onResizeStart"
            :onDrag="onDrag"
            :onDragStart="onDragStart"
            @refLineParams="getRefLineParams"
            @resizing="onResizing"
            @activated="onActivated(item)"
            @deactivated="onDeactivated"
            @resizestop="onResizestop"
            @dragstop="onDragStop"
          >
            <!-- 显示单个属性的宽高 -->
            <div v-if="item.class === 'rect'" :class="item.class">矩形显示</div>
            <!-- 单个图形宽高配置 -->
            <div class="absolute shape-width" v-if="id === item.id && !!active">
              {{ item.w }}
            </div>
            <div
              class="absolute shape-height"
              v-if="id === item.id && !!active"
            >
              {{ item.h }}
            </div>
          </vue-draggable-resizable>
          <!-- 属性配置区域 -->
          <!-- 宽高 -->
          <div class="absolute config-width">{{ stage.w }}px</div>
          <div class="absolute config-height flex align-center">
            <span>{{ stage.h }}px</span>
          </div>

          <!-- 显示画布比例 -->
          <div
            class="absolute config-scale"
            :style="comSubScale"
            v-show="showScale"
          >
            {{ (parseFloat(stage.scale) * 100).toFixed(0) }}%
          </div>
          <!-- 辅助线 -->
          <span
            class="ref-line v-line"
            v-for="item in vLine"
            v-show="item.display"
            :key="item.top"
            :style="{
              left: item.position,
              top: item.origin,
              height: item.lineLength,
            }"
          />
          <span
            class="ref-line h-line"
            v-for="item in hLine"
            v-show="item.display"
            :key="item.top"
            :style="{
              top: item.position,
              left: item.origin,
              width: item.lineLength,
            }"
          />
          <!-- 辅助线--end -->

          <!-- 属性配置区域 -->
        </vue-draggable-resizable>
      </div>
    </div>
    <board-tools />
  </div>
</template>

<script>
import boardTools from "./board-tools.vue";
import VueDraggableResizable from "./vue-draggable-resizable.vue";
import "../service-components/vue-draggable-resizable.css";
import { mapGetters } from "vuex";
import {
  add,
  hideContextmenu,
  redoAttr,
  resetStage,
  setActive,
  setId,
  setShapeConfig,
  setStage,
  setStatus,
  showContextmenu,
} from "../mixin/store";
import undoRedoManager from "../mixin/redo.undo";

let timeout; /* 全局变量用于清除百分比显示 */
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
      showScale: false,
      /* 菜单列表 */
      contextmenuList: [
        {
          text: "复原面板",
          icon: "el-icon-star-off",
          action: () => {
            resetStage.call(this);
            hideContextmenu.call(this);
          },
        },
      ],
      vLine: [],
      hLine: [],
    };
  },
  mounted() {
    this.$nextTick(() => {
      this.setParentInfo();
      resetStage.call(this);
    });
  },
  computed: {
    ...mapGetters(["stage", "templateList", "active", "id"]),
    /* 主画布样式,用于缩放 */
    comStageStyle() {
      return {
        transform: `scale(${this.stage.scale}) perspective(1px)`,
      };
    },
  },
  methods: {
    /* 拖拽相关 */
    onDrag(x, y) {
      setShapeConfig.call(this, { x, y });
    },
    /* 在开始拖拽之前 */
    onDragStart() {
      var { x, y } = this.active;
      console.log("start");
      redoAttr.call(this, { x, y });
    },

    onDragStop(x, y) {
      redoAttr.call(this, { x, y });
    },

    /* 调整大小相关 */
    onActivated(config) {
      setId.call(this, config.id);
      setActive.call(this, config);
    },
    /* 在拖拽开始之前,需要先记录撤销前的一些状态 */
    onResizeStart() {
      let { w, h } = this.active;
      console.log("1");
      redoAttr.call(this, { w, h });
    },
    onResizestop(x, y, w, h) {
      console.log("2");
      redoAttr.call(this, { w, h });
    },

    /* 失去状态清空配置 */
    onDeactivated() {
      setActive.call(this, null);
      setId.call(this, "");
    },
    /* 持续拖动 */
    onResizing(x, y, w, h) {
      // console.log(x, y, w, h);
    },
    getRefLineParams(params) {
      const { vLine, hLine } = params;
      this.vLine = vLine;
      this.hLine = hLine;
    },
    /* 子元素缩放 */
    comSubScale() {
      return {
        transform: `scale(${this.scale})`,
      };
    },
    /* 重置画布 */
    resetStage() {
      resetStage.call(this);
    },
    /* 主画布被拖拽 */
    stageDrag(x, y) {
      setStage.call(this, { x, y });
    },
    /* 设置父元素宽高 */
    setParentInfo() {
      const stage = this.$refs.stage;
      let w = stage.offsetWidth;
      let h = stage.offsetHeight;
      setStage.call(this, {
        pw: w,
        ph: h,
      });
    },
    /* 主画布右键菜单 */
    stageContenxtmenu(event) {
      showContextmenu.call(this, event.x, event.y, this.contextmenuList);
    },
    /*  */
    contextmenuAction(item) {
      item.action.call(this);
      // hideContextmenu.call(this);
    },
    stageMousedown() {
      hideContextmenu.call(this);
    },
    /*  */
    cancelEvent(event) {
      event.preventDefault();
    },
    /* 图形被放下 */
    stageDrop(event) {
      var shape = event.dataTransfer.getData("shape");
      shape = JSON.parse(shape);
      var { config } = shape;
      add.call(this, config); /* *撤销* */
      setActive.call(this, config);
      setId.call(this, config.id);
      console.log("0");
    },
  },
  watch: {
    "stage.scale"() {
      this.showScale = true;
      if (!!timeout) clearTimeout(timeout);
      timeout = setTimeout(() => {
        this.showScale = false;
      }, 1000);
    },
    templateList() {
      if (this.templateList.length > 0) {
        setStatus.call(this);
      }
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
  color: #666;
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
  overflow: hidden;
  height: 100%;
  ._main_nav_ {
    height: $nav-height;
    line-height: $nav-height;
    background: #fff;
    min-width: 800px;
    z-index: 10;
  }
  .main-board {
    height: calc(100% - 50px);
  }
}
.text-light {
  font-weight: normal;
}

.stage-class {
  border: 1px solid #ddd;
  background-color: white;
  z-index: 100;
  width: 100%;
  height: 100%;
  user-select: none;
}
.config-scale {
  left: calc(50% - 20px);
  top: calc(50% - 15px);
  background-color: #000;
  color: #fff;
  width: 40px;
  line-height: 30px;
  text-align: center;
  border-radius: 5px;
}
.stage-container {
  transform-style: preserve-3d;
}
.subitem-active {
  border: 1px solid var(--primary) !important;
}

.subitem-class {
  position: absolute;
  border: 1px solid transparent;
  .rect {
    width: 100%;
    height: 100%;
  }
}
%shape-wh {
  background-color: var(--primary);
  text-align: center;
  color: white;
  zoom: 0.8;
  border-radius: 5px;
  letter-spacing: 2px;
}
.shape-width {
  @extend %shape-wh;
  $hh: 15px;
  bottom: -$hh - 5px;
  min-width: 35px;
  line-height: $hh;
  height: $hh;
  left: calc(50% - 15px);
}
.shape-height {
  @extend %shape-wh;
  writing-mode: vertical-rl;
  right: -20px;
  padding: 5px 0;
  min-height: 25px;
  top: calc(50% - 12px);
}
</style>