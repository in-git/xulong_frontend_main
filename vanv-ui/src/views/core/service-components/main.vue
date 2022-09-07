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
            <el-button type="primary" size="mini" @click="save">预览</el-button>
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
          :prevent-deactivation="stage.preventDeactivation"
          :onDrag="stageDrag"
          @resizing="stageResizing"
          @deactivated="stageDeactivated"
        >
          <div :style="comParentStyle" class="absolute" :key="stage.w">
            <!-- 子列表 -->
            <vue-draggable-resizable
              v-for="item in templateList"
              :key="item.id"
              :parent="item.parent"
              :w="item.w"
              :h="item.h"
              :scaleRatio="stage.scale"
              :draggable="item.draggable && !stage.draggable"
              className="subitem-class"
              classNameActive="subitem-active"
              @contextmenu.stop.prevent="onContextmenu(item)"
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
              <div
                :id="item.id"
                v-if="item.class === 'rect'"
                :class="[item.class, 'flex', item.rectClass]"
                @dblclick="rectChangeText(item)"
                :contenteditable="item.editable"
                @blur="rectComfirm(item)"
                @keydown.ctrl.enter.stop.prevent="rectComfirm(item)"
                @keyup.stop="() => false"
                v-text="item.text"
              ></div>

              <!-- 
              ******
                end 
              ******
            -->
              <!-- 单个图形宽高配置 -->
              <div
                class="absolute shape-width"
                v-if="!!active && id === item.id"
              >
                {{ parseFloat(item.w) }}
              </div>
              <div
                class="absolute shape-height"
                v-if="id === item.id && !!active"
              >
                {{ parseFloat(item.h).toFixed(0) }}
              </div>
              <!-- 锁定 -->
              <div
                class="lock absolute top-0 right-0"
                v-if="!item.draggable && !item.resizable"
              >
                <i class="el-icon-lock"></i>
              </div>
            </vue-draggable-resizable>
          </div>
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
        </vue-draggable-resizable>
      </div>
    </div>
    <!-- 框选 -->
    <div class="selector" :style="comSelector" v-show="selector.show">1</div>
    <board-tools />
  </div>
</template>

<script>
import boardTools from "./board-tools.vue";
import VueDraggableResizable from "./vue-draggable-resizable.vue";
import "../service-components/style/vue-draggable-resizable.css";
import { mapGetters } from "vuex";
import subitemMixin from "./mixins/subitems.mixin";
import stageMixin from "./mixins/stage.mixin";
import {
  add,
  redoAttr,
  resetStage,
  setActive,
  setId,
  setShapeConfig,
  setStage,
  setStatus,
  showContextmenu,
} from "../mixin/store";

let timeout; /* 全局变量用于清除百分比显示 */
export default {
  mixins: [subitemMixin, stageMixin],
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
    /* 框选 */
    comSelector() {
      var { x, y, w, h } = this.selector;
      return {
        left: x + "px",
        top: y + "px",
        height: h + "px",
        width: w + "px",
      };
    },
    comParentStyle() {
      return {
        width: this.stage.w + "px",
        height: this.stage.h + "px",
      };
    },
  },
  methods: {
    /* 主画布拖拽 */
    stageResizing(x, y, w, h) {
      setStage.call(this, { w, h });
    },
    save() {},
    /* 拖拽相关 */
    onDrag(x, y) {
      setShapeConfig.call(this, { x, y });
    },
    /* 在开始拖拽之前 */
    onDragStart() {
      // redoAttr.call(this, { x, y });
    },

    onDragStop(x, y) {
      this.active.x = x;
      this.active.y = y;
      redoAttr.call(this, { x, y });
      setActive.call(this, this.active);
    },

    /* 调整大小相关 */
    onActivated(config) {
      setId.call(this, config.id);
      setActive.call(this, config);
      var { x, y, w, h } = this.active;
      redoAttr.call(this, { x, y, w, h });
    },
    /* 在拖拽开始之前,需要先记录撤销前的一些状态 */
    onResizeStart() {
      redoAttr.call(this, this.active);
    },
    onResizestop(x, y, w, h) {
      redoAttr.call(this, { x, y, w, h });
    },

    /* 失去状态清空配置 */
    onDeactivated() {
      setActive.call(this, null);
      setId.call(this, "");
    },
    /* 持续拖动 */
    onResizing(x, y, w, h) {
      // this.active.w = w;
      // this.active.h = h;
      setShapeConfig.call(this, { w, h });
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

    /*  */
    contextmenuAction(item) {
      item.action.call(this);
      // hideContextmenu.call(this);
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
      var { w, h } = config;
      shape.config.x = event.offsetX - w / 2;
      shape.config.y = event.offsetY - h / 2;
      shape.config.active = true;
      add.call(this, config); /* *撤销* */
      setActive.call(this, config);
      setId.call(this, config.id);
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
@import "./style/main";
</style>