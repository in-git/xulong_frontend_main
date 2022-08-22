<template>
  <div class="drawing-board">
    <div>
      <div
        class="x-navbar d-flex justify-content-between align-items-center p-3 px-4"
      >
        <div class="text-bold text-small d-flex align-items-center">
          <img src="../image/template.svg" class="mr-2" width="16" alt />
          <span>旭龙模板制作中心</span>
        </div>
        <div class="d-flex align-items-center">
          <div class="stage-actions">
            <!-- <div class="mr-2">
              <el-tooltip class="item" effect="dark" content="手绘模式" placement="top">
                <i class="el-icon-edit"></i>
              </el-tooltip>
            </div>-->
            <div class="mr-2" @click="downloadTemplateJSON">
              <el-tooltip
                class="item"
                effect="dark"
                content="导出模板数据"
                placement="top"
              >
                <i class="el-icon-download"></i>
              </el-tooltip>
            </div>
            <div class="scale text-muted d-flex mr-5">
              <div>
                <el-tooltip
                  class="item"
                  effect="dark"
                  content="手动微减"
                  placement="top"
                >
                  <i
                    class="el-icon-zoom-out text-green"
                    @click="enlargement(-0.1)"
                  ></i>
                </el-tooltip>
                <el-tooltip
                  class="item"
                  effect="dark"
                  content="还原到原比例"
                  placement="top"
                >
                  <i
                    class="el-icon-refresh-right text-blue mx-2"
                    @click="resetCanvas()"
                  ></i>
                </el-tooltip>
                <el-tooltip
                  class="item"
                  effect="dark"
                  content="手动微增"
                  placement="top"
                >
                  <i class="el-icon-zoom-in mr-2" @click="enlargement(0.1)"></i>
                </el-tooltip>
              </div>
              <div class="text-small">
                {{ Math.floor(stageConfig.scale * 100) }}%
              </div>
            </div>
          </div>
          <el-popconfirm
            title="将会清空所有图形,确认继续吗"
            @confirm="clearAll"
          >
            <i class="el-icon-delete text-red" slot="reference"></i>
          </el-popconfirm>
          <i
            class="el-icon-more mx-2"
            @click="showSettingbar = !showSettingbar"
          ></i>
          <!-- <el-button size="small" type="primary" @click="commit">预览</el-button> -->
        </div>
      </div>
      <div class="x-container" ref="container">
        <vue-draggable-resizable
          :w="parseInt(stageConfig.width)"
          :h="parseInt(stageConfig.height)"
          :x="advancedConfig.x"
          :y="advancedConfig.y"
          :parent="true"
          :grid="[10, 10]"
          class-name="outer-drag"
          :draggable="advancedConfig.draggable"
          :resizable="false"
          :onDrag="onDrag"
        >
          <draw-core
            ref="core"
            :templateJSON="templateJSON"
            :stageConfig="stageConfig"
            :class="{ disabled: advancedConfig.draggable }"
          ></draw-core>
        </vue-draggable-resizable>

        <!-- line -->
        <!-- 水平线 -->
        <div
          class="rule v-rule"
          v-if="advancedConfig.showRule"
          :style="comVStyle"
          v-vdrag
        >
          <div v-for="(item, k) in comVRule" class="v-rule-item" :key="k">
            <span v-show="item % 5 === 0">{{ item }}</span>
          </div>
        </div>

        <!-- 垂直线 -->
        <div
          class="rule h-rule"
          :style="comHStyle"
          v-if="advancedConfig.showRule"
          v-hdrag
        >
          <div class="h-rule-item" v-for="(item, k) in comHRule" :key="k">
            <span v-show="item % 5 === 0">{{ item }}</span>
          </div>
        </div>

        <div class="line move-v-line" :style="comMoveVLineStyle"></div>
        <div class="line move-h-line" :style="comMoveHLineStyle"></div>
      </div>
    </div>

    <Settingbar v-if="showSettingbar"></Settingbar>
  </div>
</template>

<script>
import drawCore from "./core/draw-core.vue";
import { mapGetters } from "vuex";
import draggableResizableVue from "../component/vue-draggable-resizable.vue";
import {
  clearTemplateJSON,
  setStageConfig,
  setAdvancedConfig,
} from "../mixin/store.utils";
import Settingbar from "./settingbar.vue";
export default {
  components: {
    drawCore,
    Settingbar,
    draggableResizableVue,
  },
  mounted() {
    this.$nextTick(() => {
      var container = this.$refs.container;
      this.containerWidth = container.offsetWidth;
      this.containerHeight = container.offsetHeight;
    });
  },
  computed: {
    ...mapGetters([
      "stageConfig",
      "templateJSON",
      "advancedConfig",
      "activeObject",
    ]),
    comVRule() {
      var cm = this.containerWidth / 10;
      for (let index = -cm; index < cm; index++) {
        this.vRule.push(Math.floor(index));
      }
      return this.vRule;
    },
    comVStyle() {
      var { x } = this.advancedConfig;
      return {
        left: -this.containerWidth + 10 + x + "px",
      };
    },
    comHStyle() {
      var { y } = this.advancedConfig;
      return {
        top: y - this.containerHeight + 60 + "px",
      };
    },
    /* 计算尺子的高度 */
    comHRule() {
      var cm = this.containerHeight / 10; /* 十个单位的像素点 */
      for (let index = -cm; index <= cm; index++) {
        this.hRule.push(Math.floor(index));
      }
      return this.hRule;
    },
    comMoveHLineStyle() {
      if (!this.activeObject) return;
      var { x } = this.advancedConfig;
      var { x: ax, width: w } = this.activeObject;
      var { scale } = this.stageConfig;
      return {
        left: ax * scale + x * scale + "px",
        width: w * scale + "px",
      };
    },
    /* 垂直 */
    comMoveVLineStyle() {
      var { y } = this.advancedConfig;
      var { scale } = this.stageConfig;
      if (!this.activeObject) return;
      return {
        top: this.activeObject.y * scale + y * scale + "px",
        height: this.activeObject.height * scale + "px",
      };
    },
  },
  data() {
    return {
      showSettingbar: false,
      vRule: [],
      hRule: [],
      containerWidth: 0,
      containerHeight: 0,
      multiple: 1,
      showPreview: false,
      previewImage: {
        image: "",
        loading: true,
        show: false,
      },
      src: "",
    };
  },
  directives: {
    /* 水平拖拽 */
    vdrag: {
      inserted: function (el) {
        el.onmousedown = function (e) {
          var disx = e.pageX - el.offsetLeft;
          document.onmousemove = function (e) {
            el.style.left = e.pageX - disx + "px";
          };
          document.onmouseup = function () {
            document.onmousemove = document.onmouseup = null;
          };
        };
      },
    },
    hdrag: {
      /* 垂直拖拽 */
      inserted: function (el) {
        el.onmousedown = function (e) {
          var disy = e.pageY - el.offsetTop;
          document.onmousemove = function (e) {
            el.style.top = e.pageY - disy + "px";
            // el.style.top = range(e.pageY - disy, -100, 100) + "px";
          };
          document.onmouseup = function () {
            document.onmousemove = document.onmouseup = null;
          };
        };
      },
    },
  },
  methods: {
    commit() {
      this.$bus.$emit("commit");
    },
    /* 拖拽 */
    onDrag(x, y) {
      setAdvancedConfig.call(this, { key: "x", value: x });
      setAdvancedConfig.call(this, { key: "y", value: y });
    },
    /* 放大 */
    enlargement(arg) {
      if (arg === 0) {
        scale = 1;
      }
      var scale = this.stageConfig.scale + arg;
      setStageConfig.call(this, {
        scale,
      });
    },
    /* 重置canvas */
    resetCanvas() {
      setStageConfig.call(this, {
        scale: 1,
      });
    },
    /* 清空图形 */
    clearAll() {
      this.$message.success("删除所有图形");
      clearTemplateJSON.call(this);
    },
    /* 下载模板数据 */
    downloadTemplateJSON() {
      var data = this.templateJSON;
      if (data.length > 0) {
        this.exportFile(JSON.stringify(data), "模板数据.json");
        this.$message.success("成功导出");
      } else {
        this.$message.warning("没有数据导出");
      }
    },
    /* 导出文件 */
    exportFile(data, name) {
      var urlObject = window.URL || window.webkitURL || window;
      var blob = new Blob([data]);
      var link = document.createElement("a");
      link.href = urlObject.createObjectURL(blob);
      link.download = name;
      link.click();
    },
  },
};
</script>

<style lang="scss" scoped>
%abs-center {
  display: inline-flex;
  justify-content: center;
  align-items: center;
}
/* 垂直线 */
.move-v-line {

  height: 100%;
  width: 1px;
  background-color: darken(burlywood, 20%);
}
/* 水平线 */
.move-h-line {
  width: 100%;
  height: 1px;
  background-color: darken(burlywood, 20%);
}
.rule,
.line {

  position: absolute;
  top: 0;
  left: 0;
  font-size: 12px;
  color: darken(burlywood, 20%);
  cursor: grab;
  &:active {
    cursor: grabbing;
  }
  div:nth-child(1) {
    border: none !important;
  }

  div:nth-child(1) span {
    display: none;
  }

  span {
    zoom: 0.8;
  }
}
.h-rule {
   z-index: 100;
  .h-rule-item {
    height: 9px;
    border-top: burlywood solid 1px;
    width: 10px;
    span {
      width: 45px;
      display: inline-block;
      text-align: right;
    }
    &:nth-child(5n + 1) {
      width: 20px;
    }
  }
}

.v-rule {
  border-top: 1px solid #e7e7e7;
  border-right: none;
  white-space: nowrap;
  .v-rule-item {
    display: inline-block;
    white-space: nowrap;
    vertical-align: top;
    border-left: burlywood solid 1px;
    width: 10px;
    height: 10px;
    &:nth-child(5n + 1) {
      height: 20px;
    }
    span {
      margin-top: 15px;
      display: inline-block;
    }
  }
}

.drawing-board {
  display: grid;
  column-gap: 20px;
  height: 100%;
  width: 100%;
  border-radius: var(--border-radius);
  position: relative;
  overflow: hidden;
}

.x-navbar {
  box-shadow: 0px 4px 4px #74747414;
  line-height: 30px;

  i {
    cursor: pointer;
  }
}

.x-container {
  position: relative;
  width: 100%;
  height: calc(100% - 68px);
  background-color: #f5f6f7;
  overflow: hidden;
  //   box-shadow: 0 4px 8px rgb(84 81 81 / 15%);
}

.stage-actions {
  display: flex;
  margin-right: 20px;
  padding: 0 10px;
  justify-content: space-between;
  min-width: 120px;
  align-items: center;

  .scale {
    line-height: 16px;
  }

  /* 预览图 */
  .preview-image {
    position: absolute;
    top: calc(100% + 20px);
    width: 300px;
    height: 200px;
    background-color: white;
    left: -150px;
    z-index: 10;
  }
}
.disabled {
  pointer-events: none;
}
.outer-drag {
  display: inline-block;
  width: fit-content;
  &::before {
    content: "";
    width: 1000%;
    height: 1000%;
    left: -100%;
    top: -100%;
    position: absolute;
  }
}
</style>
