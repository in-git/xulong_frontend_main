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
        id="stage"
        class="w-100 h-100 stage-container"
        @drop="stageDrop"
        @dragover.prevent="stageDragover"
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
          :snap-tolerance="2"
          :prevent-deactivation="stage.preventDeactivation"
          :onDrag="stageDrag"
          @resizing="stageResizing"
          @deactivated="stageDeactivated"
          :class="{ 'drag-mode': dragMode }"
          :active="false"
        >
          <!-- 子列表 -->
          <vue-draggable-resizable
            v-for="item in templateList"
            :className="`subitem-class ${
              item.hasBorder ? 'has-border' : 'no-border'
            }`"
            classNameActive="subitem-active"
            :key="item.id"
            :parent="item.parent"
            :w="item.w"
            :h="item.h"
            :scaleRatio="stage.scale"
            :draggable="item.draggable && !stage.draggable && !item.lock"
            :resizable="item.resizable && !item.lock"
            :x="item.x"
            :y="item.y"
            :grid="[1, 1]"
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
            :active="false"
          >
            <!-- 静态图形 -->
            <!-- 矩形 -->
            <div
              :id="item.id"
              v-if="item.type === 'rect'"
              :class="[item.type, 'flex', item.rectClass]"
              :style="rectStyle(item)"
            >
              <div
                v-text="item.text"
                v-if="!item.editable"
                class="w-100 h-100 text"
                :class="[{ 'item-active': item.isActive }, 'fixed']"
              ></div>
            </div>

            <!-- 字体 -->
            <div
              :id="item.id"
              v-if="item.type === 'text'"
              class="text w-100 h-100"
              @keyup.stop="() => false"
              @dblclick="changeTextMode(item)"
            >
              <div
                v-text="item.text"
                v-if="!item.editable"
                :class="[
                  item.textPosition,
                  {
                    'item-active': item.isActive,
                  },
                  'fixed',
                ]"
                class="w-100 h-100"
                :style="textStyle(item)"
              ></div>
              <textarea v-else @blur="textComfirm(item)" v-model="item.text">
              </textarea>
            </div>

            <!-- 图片 -->
            <div
              v-if="item.type === 'image'"
              class="image w-100 h-100"
              :id="item.id"
            >
              <div
                v-if="item.src.length === 0"
                class="w-100 h-100 flex-s flex"
                :class="[{ 'item-active': item.isActive }, 'fixed']"
                @dblclick.stop="uploadFile"
              >
                <div>
                  <div class="text-center justify-center">
                    <el-button
                      class="py-0"
                      type="text"
                      size="mini"
                      @click="uploadFile"
                    >
                      <i class="el-icon-plus"></i>
                    </el-button>
                  </div>
                  <div
                    class="mt-4 text-nowrap text-6 text-center text-gray"
                  ></div>
                </div>
              </div>

              <img
                v-else
                :src="item.src"
                class="w-100 h-100"
                @dblclick.stop="uploadFile"
              />
            </div>

            <!-- 二维码图片 -->
            <div
              v-if="item.type === 'qrcode'"
              :id="item.id"
              :class="[
                { 'item-active': item.isActive },
                'fixed w-100 h-100 flex flex-s qrcode',
              ]"
            >
              <div v-if="item.preivew"></div>
              <div
                v-else
                :style="{ backgroundImage: `URL(${item.preview})` }"
                class="w-100 h-100 qrcode"
              >
                <!-- <img :src="item.preview" alt="preivew" class="w-100" /> -->
              </div>
            </div>
            <!-- 条形码图片 -->
            <div
              v-if="item.type === 'barcode'"
              :id="item.id"
              :style="{ backgroundImage: `URL(${item.preview})` }"
              :class="[
                { 'item-active': item.isActive },
                'fixed w-100 h-100 flex flex-s barcode',
              ]"
            >
              <div v-if="item.preivew"></div>
              <div v-else>
                <!-- <img :src="item.preview" alt="" /> -->
              </div>
            </div>
            <!-- 视频 -->
            <div
              v-if="item.type === 'video'"
              :id="item.id"
              :class="[
                { 'item-active': item.isActive },
                'fixed w-100 h-100 flex flex-s barcode',
              ]"
              @dblclick="uploadVideo"
            >
              <video
                v-if="item.src"
                :width="item.w"
                :height="item.h"
                autoplay
              >
                <source :src="item.src" type="video/mp4" />
              </video>
              <div v-else>视频</div>
            </div>

            <!-- 动态图形 -->
            <div
              v-if="item.type === 'd-image'"
              :id="item.id"
              :class="[
                { 'item-active': item.isActive },
                'w-100 h-100 flex flex-s p-1 dynamic-shape fixed',
              ]"
            >
              {{ t["图片"] }}
            </div>
            <!-- 动态二维码图片 -->
            <div
              v-if="item.type === 'd-qrcode'"
              :id="item.id"
              :class="[
                { 'item-active': item.isActive },
                'w-100 h-100 flex flex-s p-1 dynamic-shape fixed',
              ]"
            >
              {{ t["二维码"] }}
            </div>
            <!-- 动态条形码图片 -->
            <div
              v-if="item.type === 'd-barcode'"
              :id="item.id"
              :class="[
                { 'item-active': item.isActive },
                'fixed dynamic-shape w-100 h-100 flex flex-s p-1',
              ]"
            >
              {{ t["条形码"] }}
            </div>
            <!-- 动态文字 -->
            <div
              :id="item.id"
              v-if="item.type === 'd-text'"
              class="text w-100 h-100"
              :style="textStyle(item)"
              @keyup.stop="() => false"
              @dblclick="changeTextMode(item)"
            >
              <div
                v-text="item.text"
                v-if="!item.editable"
                :class="[
                  item.textPosition,
                  { 'item-active': item.isActive },
                  'fixed',
                ]"
                class="w-100 h-100"
                :style="textStyle(item)"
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
            <!--
              ******
                end
              ******
            -->
            <!-- 单个图形宽高配置 -->
            <div class="fixed shape-width" v-if="id === item.id">
              {{ parseFloat(item.w).toFixed(0) }}
            </div>
            <div class="fixed shape-height" v-if="id === item.id">
              {{ parseFloat(item.h).toFixed(0) }}
            </div>
            <!-- 锁定 -->
            <div class="lock absolute top-0 right-0" v-if="item.lock">
              <i class="el-icon-lock"></i>
            </div>
          </vue-draggable-resizable>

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
    <!-- 框选 ,仅当拖出一定距离才显示-->
    <div
      class="selector"
      :style="comSelector"
      v-show="
        selector.show && Math.abs(selector.w) > 5 && Math.abs(selector.h) > 5
      "
    ></div>
    <!-- 显示画布比例 -->
    <div class="absolute config-scale" v-show="showScale">
      {{ (parseFloat(stage.scale) * 100).toFixed(0) }}%
    </div>
    <board-tools />
    <x-help
      :bottom="50"
      :right="400"
      :link="'http://192.168.0.31:9099/start.html'"
    ></x-help>
    <!-- 文件上传 -->
    <form id="fileForm">
      <input type="file" ref="staticImage" hidden :key="id" />
    </form>

    <image-box v-if="imageBox.show" />

    <!-- 迷你工具箱 -->
  </div>
</template>

<script>
import boardTools from "./board-tools.vue";
import VueDraggableResizable from "./vue-draggable-resizable.vue";
import "../service-components/style/vue-draggable-resizable.css";
import { mapGetters } from "vuex";
import subitemMixin from "./mixins/subitems.mixin";
import stageMixin from "./mixins/stage.mixin";
import ImageBox from "./image-box.vue";
import {
  add,
  redoAttr,
  resetSelectedGroup,
  resetStage,
  setById,
  setId,
  setShapeConfig,
  setStage,
  setStatus,
  setTemplateList,
  zoom,
} from "../mixin/store";
import ManNav from "./man-nav.vue";
import {
  checkImgType,
  fileToBase64,
  floatAdd,
  floatSub,
  uuid,
} from "../mixin/utils";
import { getById } from "../mixin/store.utils";
import { setPageType } from "../mixin/addon.store";
import XHelp from "@/components/Help/index";
import staticImage from "../data/static";
import Axios from "axios";
import { getToken } from "@/utils/auth";

let timeout; /* 全局变量用于清除百分比显示 */
export default {
  mixins: [subitemMixin, stageMixin],
  components: { boardTools, VueDraggableResizable, ManNav, XHelp, ImageBox },
  created() {
    this.t = this.$t("模板模块");
  },
  data() {
    return {
      /* 显示缩放百分比 */
      showScale: false,
      vLine: [],
      hLine: [],
      activeId: false,
      /*  */
      dragMode: false,
      t: undefined,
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
  },
  computed: {
    ...mapGetters([
      "stage",
      "templateList",
      "active",
      "id",
      "selectedGroup",
      "config",
      "imageBox",
    ]),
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
    uploadVideo() {
      const fileForm = document.getElementById("fileForm");
      const staticImage = this.$refs.staticImage;
      fileForm.reset();
      staticImage.accept = "video/*";
      staticImage.click();
      staticImage.oninput = () => {
        const files = staticImage.files;
        if (files.length > 0) {
          const video = files[0];
          console.log(video);

          const form = new FormData();
          form.append("file", video);
          const uploadURL = `/v2/sys/api/upload`;
          console.log(getToken());
          Axios.post(
            process.env.VUE_APP_BASE_HOST + "/epts-api" + uploadURL,
            form,
            {
              headers: {
                Authorization: "Bearer " + getToken(),
                ContentType: "multipart/form-data",
              },
            }
          ).then((res) => {
            const src = res.data.data;
            setById.call(this, this.id, {
              src,
            });
          });
        }
      };
    },
    /* 点击上传文件 */
    uploadFile() {
      const staticImage = this.$refs.staticImage;
      staticImage.click();
      staticImage.oninput = () => {
        var files = staticImage.files;
        if (files.length > 1) {
          this.$message.warning("目前仅支持处理单个图片");
          return;
        } else if (files.length === 1) {
          var file = files[0];
          if (!checkImgType(file.name)) {
            this.$message.warning("上传的不是图片");
            return;
          } else {
            var item = getById.call(this, this.id);
            fileToBase64(file).then((base64) => {
              this.checkImage(base64).then((bool) => {
                if (!bool) {
                  item.src = base64;
                  this.$bus.$emit("upload");
                }
              });
            });
            return;
          }
        }
      };
    },
    /* 鼠标滚轮放大缩小 */
    wheelEvent(event) {
      event.preventDefault();
      var res = floatSub(this.stage.scale, 0.1);
      if (event.deltaY > 0) {
        zoom.call(this, res);
      } else {
        zoom.call(this, floatAdd(this.stage.scale, 0.1));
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
      redoAttr.call(this, { x, y });
    },
    /* 失去状态清空配置 */
    onDeactivated() {
      setId.call(this, "");
      resetSelectedGroup.call(this);
    },
    /* 激活 */
    onActivated(config) {
      if (config.lock) return;
      setPageType.call(this, 1);
      setId.call(this, config.id);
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
      var item = getById.call(this, this.id);
      /* 判断二维码 */
      if (item.type === "qrcode" || item.type === "d-qrcode") {
        item.qrConfig.size = w;
        setById.call(this, this.id, {
          qrConfig: item.qrConfig,
        });
      } else if (item.type === "barcode" || item.type === "d-barcode") {
        item.barcodeConfig.w = w;
        item.barcodeConfig.w = w;
        setById.call(this, this.id, {
          barcodeConfig: item.barcodeConfig,
        });
      }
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
    checkImage(base64) {
      return new Promise((res) => {
        var tempImage = new Image();
        tempImage.src = base64;
        tempImage.onload = () => {
          var size = tempImage.width > 800;
          if (size) {
            this.$message("图片过大");
          }
          res(size);
        };
      });
    },
    /*  */
    cancelEvent(event) {
      event.preventDefault();
    },
    /* 图形被放下 */
    stageDrop(event) {
      event.preventDefault();
      this.dragMode = false;
      var files = event.dataTransfer.files;
      if (files.length > 1) {
        this.$message.warning("暂时不支持多文件上传,仅保留第一个");
        return;
      }
      if (files.length > 0) {
        var file = files[0];
        const name = file.name;
        var isJson = /.json/.test(name);

        if (checkImgType(name)) {
          fileToBase64(file).then((base64) => {
            function createNewImage() {
              var image = staticImage[2];
              image = JSON.parse(JSON.stringify(image));
              for (const key in this.config) {
                if (!image.config[key]) {
                  image.config[key] = this.config[key];
                }
              }
              var { w: sw, h: sh } = this.stage;
              var canvas = document.createElement("canvas");
              document.body.append(canvas);
              canvas.id = "anycanvas";
              canvas.hidden = "true";
              var canvas = document.querySelector("#anycanvas");
              const ctx = canvas.getContext("2d");
              var tempImage = new Image();
              tempImage.src = base64;
              tempImage.onload = () => {
                // if (tempImage.width > this.stage.w) {
                //   this.$message.warning(
                //     "你选择的图片像素过大，渲染需要花费很长时间，建议更换图片"
                //   );
                // }
                var { width, height } = tempImage;
                var ratio = width / height;
                image.config.src = base64;
                image.config.w = 50;
                image.config.h = 50 / ratio;
                image.config.id = uuid();
                image.config.y = sh / 2 - 50 / ratio;
                image.config.x = sw / 2 - 50 / ratio;
                add.call(this, image.config);
              };
            }
            /* 如果选择组件 */
            if (this.id) {
              const currentObject = getById.call(this, this.id);
              if (currentObject.type === "image") {
                currentObject.src = base64;
                /* 当文件上传完毕后,向组件传递信息 */
                this.$bus.$emit("upload");
              } else {
                createNewImage.call(this);
              }
            } else {
              /* 如果没有选择 ,新建一个组件*/
              createNewImage.call(this);
            }
          });
        } else if (isJson) {
          var reader = new FileReader(); //新建一个FileReader
          reader.readAsText(file, "UTF-8"); //读取文件
          reader.onload = (evt) => {
            //读取完文件之后会回来这里 这是个异步
            var content = evt.target.result; // 读取文件内容
            /* 处理JSON */
            var json = JSON.parse(content);
            /* 是图形数组 */
            /* 处理全部参数 */
            if (
              json.hasOwnProperty("stage") ||
              json.hasOwnProperty("templateList")
            ) {
              setStage.call(this, json.stage);
              setTemplateList.call(this, json.templateList);
            }
            /* 仅处理画布参数 */
            if (json.hasOwnProperty("stage")) {
              setStage.call(this, json.stage);
            }
            /* 仅仅处理图形参数 */
            if (json.hasOwnProperty("templateList")) {
              setTemplateList.call(this, json.templateList);
            }
            return;
          };
        }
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
    /* 清理弹出提示信息 */
    "stage.scale"() {
      this.showScale = true;
      if (!!timeout) clearTimeout(timeout);
      timeout = setTimeout(() => {
        this.showScale = false;
      }, 1000);
    },
    /* 设置撤销反撤销的状态 */
    templateList() {
      if (this.templateList.length > 0) {
        setStatus.call(this);
      }
    },
  },
  destroyed() {
    window.removeEventListener("wheel", this.wheelEvent);
  },
};
</script>

<style lang="scss" scoped>
@import "./style/main";
</style>
