<template>
  <div class="core-main flex-1 relative mx-2">
    <man-nav></man-nav>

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
          :w="stage.w"
          :h="stage.h"
          className="stage-class absolute"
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
              v-for="(item, key) in templateList"
              :className="`subitem-class ${
                item.hasBorder ? 'has-border' : 'no-border'
              }`"
              classNameActive="subitem-active"
              :key="key"
              :parent="item.parent"
              :w="item.w"
              :h="item.h"
              :scaleRatio="stage.scale"
              :draggable="item.draggable && !stage.draggable && !item.lock"
              :resizable="item.resizable && !item.lock"
              :x="item.x"
              :y="item.y"
              :grid="item.grid"
              :z="item.z"
              :axis="item.axis"
              :minHeight="item.minHeight"
              :minWidth="item.minWidth"
              :lockAspectRatio="item.lockAspectRatio"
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
              @contextmenu.stop.prevent="onContextmenu(item)"
              :class="[{ 'item-active': activeId == item.id }]"
            >
              <!-- 矩形 -->
              <div
                :id="item.id"
                v-if="item.class === 'rect'"
                :class="[item.class, 'flex', item.rectClass]"
                @dblclick="changeTextMode(item)"
                @keydown.ctrl.enter.stop.prevent="textComfirm(item)"
                @keyup.stop="() => false"
                :style="rectStyle(item)"
              >
                <!-- {{ item.text }} -->

                <div
                  v-text="item.text"
                  v-if="!item.editable"
                  class="w-100 h-100 text"
                ></div>
                <textarea
                  v-else
                  class="w-100 h-100"
                  @blur="textComfirm(item)"
                  v-model="item.text"
                >
                </textarea>
              </div>

              <!-- 字体 -->
              <div
                :id="item.id"
                v-if="item.class === 'text'"
                class="text w-100 h-100"
                :style="textStyle(item)"
                @keyup.stop="() => false"
                @dblclick="changeTextMode(item)"
                @keydown.ctrl.enter.stop.prevent="textComfirm(item)"
              >
                <div
                  v-text="item.text"
                  v-if="!item.editable"
                  class="w-100 h-100"
                  :style="{ 'white-space': item.wrap ? 'initial' : 'nowrap' }"
                ></div>
                <textarea
                  v-else
                  class="w-100 h-100"
                  @blur="textComfirm(item)"
                  v-model="item.text"
                  :style="{ height: item.h + 'px' }"
                >
                </textarea>
              </div>

              <div
                v-if="item.class === 'image'"
                class="image w-100 h-100"
                :id="item.id"
              >
                <div v-show="!item.mode" class="w-100 h-100 flex-s flex">
                  <div>
                    <div class="flex align-center justify-center">
                      <el-button type="text" size="mini" @click="uploadFile"
                        >点击</el-button
                      >
                      或
                      <div>
                        <el-button type="text" size="mini" disabled>
                          拖拽
                        </el-button>
                      </div>
                    </div>
                    <div class="mt-4">图片到这里上传</div>
                    {{ item.mode }}
                  </div>
                </div>

                <canvas :id="'canvas' + item.id" v-show="item.mode"></canvas>
              </div>
              <!-- 
              ******
                end 
              ******
            -->
              <!-- 单个图形宽高配置 -->
              <div class="absolute shape-width" v-if="id === item.id">
                {{ parseFloat(item.w).toFixed(0) }}
              </div>
              <div class="absolute shape-height" v-if="id === item.id">
                {{ parseFloat(item.h).toFixed(0) }}
              </div>
              <!-- 锁定 -->
              <div class="lock absolute top-0 right-0" v-if="item.lock">
                <i class="el-icon-lock"></i>
              </div>
            </vue-draggable-resizable>
          </div>

          <!-- 框选后的盒子 -->
          <vue-draggable-resizable
            className="selected-rect"
            :parent="true"
            :resizable="false"
            :active="false"
            :x="group.x"
            :y="group.y"
            :w="group.w"
            :h="group.h"
            v-if="selectedGroup.show"
            :onDrag="selectDrag"
            :scaleRatio="stage.scale"
            :z="1000"
          ></vue-draggable-resizable>
          <!-- 属性配置区域 -->
          <!-- 宽高 -->
          <div class="absolute config-width">{{ stage.w }}px</div>
          <div class="absolute config-height flex align-center">
            <span>{{ stage.h }}px</span>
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
    <div class="selector" :style="comSelector" v-show="selector.show"></div>
    <!-- 显示画布比例 -->
    <div class="absolute config-scale" :style="comSubScale" v-show="showScale">
      {{ (parseFloat(stage.scale) * 100).toFixed(0) }}%
    </div>
    <board-tools />
    <help></help>
    <!-- 文件上传 -->
    <input type="file" ref="staticImage" hidden />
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
  resetSelectedGroup,
  resetStage,
  setId,
  setShapeConfig,
  setStage,
  setStatus,
  zoom,
} from "../mixin/store";
import ManNav from "./man-nav.vue";
import { checkImgType, fileToBase64, isImage } from "../mixin/utils";
import Help from "./help.vue";
import { getById } from "../mixin/store.utils";
import { fabric } from "fabric";
let timeout; /* 全局变量用于清除百分比显示 */
export default {
  mixins: [subitemMixin, stageMixin],
  components: { boardTools, VueDraggableResizable, ManNav, Help },
  data() {
    return {
      showScale: false,
      vLine: [],
      hLine: [],
      activeId: false,
    };
  },
  mounted() {
    this.$nextTick(() => {
      this.setParentInfo();
      resetStage.call(this);
      var mainBoard = document.querySelector(".main-board");
      mainBoard.addEventListener("wheel", this.wheelEvent, {
        passive: false,
      });
    });

    this.$bus.$on("activeId", this.setActiveId);
  },
  computed: {
    ...mapGetters(["stage", "templateList", "active", "id", "selectedGroup"]),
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
    uploadFile() {
      const staticImage = this.$refs.staticImage;
      staticImage.click();

      staticImage.onchange = () => {
        var files = staticImage.files;
        if (files.length > 1) {
          this.$message.warning("目前仅支持处理单个图片");
          return;
        } else if (files.length === 1) {
          var file = files[0];

          /* 使用fabric处理 */
          var { id, w, h } = getById.call(this, this.id);
          var item = getById.call(this, this.id);

          fileToBase64(file).then((imageBase64) => {
            this.$nextTick(() => {
              item.mode = true;
              const canvas = new fabric.Canvas("canvas" + id, {
                width: w,
                height: h,
                selection: false,
              });
              console.log(imageBase64);
              new fabric.Image.fromURL(
                imageBase64,
                (image) => {
                  console.log("加载完成", image);
                  image.width = w;
                  image.height = h;
                  canvas.add(image);
                },
                {
                  top: 0,
                  left: 0,
                  // scaleX: imgScale,
                  // scaleY: imgScale,
                }
              );
              canvas.renderAll();
            });
          });

          if (checkImgType(file.name)) {
          } else {
            this.$message.warning("上传的不是图片");
            return;
          }
        }
      };
    },
    /* emit,鼠标移动到图层上高亮 */
    setActiveId(id) {
      this.activeId = id;
    },
    /* 鼠标滚轮放大缩小 */
    wheelEvent(event) {
      event.preventDefault();
      if (event.deltaY > 0) {
        zoom.call(this, this.stage.scale - 0.1);
      } else {
        zoom.call(this, this.stage.scale + 0.1);
      }
    },
    /* 主画布拖拽 */
    stageResizing(x, y, w, h) {
      setStage.call(this, { w, h });
    },

    /* 拖拽相关 */
    onDrag(x, y) {
      setShapeConfig.call(this, { x, y });
    },
    /* 在开始拖拽之前 */
    onDragStart() {
      // redoAttr.call(this, { x, y });
    },

    onDragStop(x, y) {
      // this.active.x = x;
      // this.active.y = y;
      redoAttr.call(this, { x, y });
    },
    /* 失去状态清空配置 */
    onDeactivated() {
      setId.call(this, "");
      resetSelectedGroup.call(this);
    },
    /* 激活 */
    onActivated(config) {
      if (config.lock == false) {
        setId.call(this, config.id);
      }
      var { x, y, w, h } = config;
      redoAttr.call(this, { x, y, w, h });
    },
    /* 在拖拽开始之前,需要先记录撤销前的一些状态 */
    onResizeStart() {
      // redoAttr.call(this, this.active);
    },
    onResizestop(x, y, w, h) {
      redoAttr.call(this, { x, y, w, h });
    },

    /* 持续拖动 */
    onResizing(x, y, w, h) {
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
    cancelEvent(event) {
      event.preventDefault();
    },
    /* 图形被放下 */
    stageDrop(event) {
      event.preventDefault();
      console.log(event.dataTransfer.files);
      var files = event.dataTransfer.files;
      if (files.length > 1) {
        this.$message.warning("暂时不支持多文件上传,仅保留第一个");
        return;
      }
      if (files.length > 0) {
        var file = files[0];
        const name = file.name;
        var isJson = /.json/.test(name);
        console.log(isImage(name));
        var reader = new FileReader(); //新建一个FileReader
        reader.readAsText(file, "UTF-8"); //读取文件
        reader.onload = function (evt) {
          //读取完文件之后会回来这里 这是个异步
          var content = evt.target.result; // 读取文件内容
          /* 处理JSON */
          if (isJson) {
            var json = JSON.parse(content);
            /* 是图形数组 */
            if (json instanceof Array) {
            }
            return;
          }
          if (isImage(name)) {
            console.log("是图片");
          }
        };
      } else {
        /* 是拖拽左侧的图形 */
        var shape = event.dataTransfer.getData("shape");
        shape = JSON.parse(shape);
        var { config } = shape;
        var { w, h } = config;
        shape.config.x = event.offsetX - w / 2;
        shape.config.y = event.offsetY - h / 2;
        shape.config.active = true;

        add.call(this, config); /* *撤销* */
      }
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
  destroyed() {
    this.$bus.$off("isLight", this.setActiveId);
    window.removeEventListener("wheel", this.wheelEvent);
  },
};
</script>

<style lang="scss" scoped>
@import "./style/main";
</style>