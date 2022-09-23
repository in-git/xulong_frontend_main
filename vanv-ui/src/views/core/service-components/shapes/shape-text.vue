<template>
  <div>
    <!-- 折叠面板 -->
    <config-collapse
      :title="'字体配置'"
      :active="collapse.baseConfig"
      @toggle="collapse.baseConfig = !collapse.baseConfig"
      class="mb-4"
    >
      <config-panel title="文字内容" align="top">
        <el-input v-model="text" type="textarea" resize="none" />
      </config-panel>
      <config-panel title="字体大小" align="center">
        <el-select v-model="fontSize" placeholder="请选择">
          <el-option
            v-for="item in fontSzieList"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          >
          </el-option>
        </el-select>
      </config-panel>
      <config-panel title="字体" align="center">
        <el-select v-model="fontFamily" placeholder="请选择">
          <el-option
            v-for="item in fontFamilyList"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          >
          </el-option>
        </el-select>
      </config-panel>
      <config-panel title="字体颜色">
        <color-picker
          :color.sync="textColor"
          :active="textColor"
        ></color-picker>
      </config-panel>
      <config-panel title="背景颜色">
        <color-picker :color.sync="bgcolor" :active="bgcolor"></color-picker>
      </config-panel>

      <config-panel title="字体装饰" align="center">
        <ul class="flex justify-between font-style px-4">
          <li
            class="flex align-center cursor-pointer justify-center"
            v-for="(v, k) in fontStyleList"
            :key="k"
            @click="v.actions(v)"
            :class="{ active: v.active }"
          >
            <img :src="v.img" width="18" alt="img" />
          </li>
        </ul>
      </config-panel>
    </config-collapse>

    <!-- 文本对齐 -->
    <config-collapse
      :title="'字体对齐'"
      :active="collapse.position"
      @toggle="collapse.position = !collapse.position"
    >
      <config-panel title="自动换行">
        <slider-switch
          :list="wrap.list"
          :active.sync="wrap.value"
        ></slider-switch>
      </config-panel>

      <config-panel title="自动宽高">
        <el-button class="w-100" size="mini" @click="verify">校准</el-button>
      </config-panel>

      <config-panel title="文本对齐" align="top" class="mt-2">
        <flex-position
          :position.sync="position"
          :active="position"
        ></flex-position>
      </config-panel>
    </config-collapse>
    <!-- 测量文本的宽高 -->
    <div
      :style="comMeasureConfigStyle"
      class="measure-text"
      ref="measureText"
      v-text="measureConfig.text"
    ></div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import ColorPicker from "../../components/color-picker.vue";
import ConfigCollapse from "../../components/config-collapse.vue";
import configPanel from "../../components/config-panel.vue";
import FlexPosition from "../../components/flex-position.vue";
import SliderSwitch from "../../components/slider-switch.vue";
import { booleanList } from "../../data/common";
import { bold, setDecoration, setFontStyle } from "../../mixin/font.store";
import { setById } from "../../mixin/store";
import { getById } from "../../mixin/store.utils";
export default {
  components: {
    configPanel,
    ColorPicker,
    FlexPosition,
    ConfigCollapse,
    SliderSwitch,
  },
  data() {
    return {
      text: "",
      /* 激活字体样式选择 */
      fontStyleList: [
        {
          img: require("../../image/font/b.svg"),
          desc: "加粗",
          active: false,
          keyword: "bold",
          actions: (item) => {
            bold.call(this);
            item.active = !item.active;
          },
        },
        {
          img: require("../../image/font/u.svg"),
          desc: "下划线",
          active: false,
          keyword: "decoration",
          actions: (item) => {
            item.active = !item.active;
            var item = getById.call(this, this.id);
            if (item.decoration === "line-through" || !item.decoration) {
              setDecoration.call(this, "underline");
            } else if (item.decoration === "underline") {
              setDecoration.call(this, null);
            }
            this.fontStyleList[2].active = false;
          },
        },
        {
          img: require("../../image/font/s.svg"),
          desc: "删除线",
          active: false,
          keyword: "decoration",
          actions: (item) => {
            item.active = !item.active;
            var item = getById.call(this, this.id);
            if (item.decoration === "underline" || !item.decoration) {
              setDecoration.call(this, "line-through ");
            } else if (item.decoration === "line-through ") {
              setDecoration.call(this, null);
            }
            this.fontStyleList[1].active = false;
          },
        },
        {
          img: require("../../image/font/i.svg"),
          desc: "倾斜",
          active: false,
          keyword: "fontStyle",
          actions: (item) => {
            item.active = !item.active;
            setFontStyle.call(this);
          },
        },
      ],
      fontSize: 12,
      fontSzieList: [],
      textColor: "black",
      bgcolor: "white",

      wrap: {
        value: true,
        list: booleanList,
      },
      /* 折叠面板 */
      collapse: {
        baseConfig: true,
        position: false,
      },

      /* 字体列表 */
      fontFamilyList: [
        {
          value: "",
          label: "默认字体",
        },
        {
          value: "zfull",
          label: "zfull",
        },
      ],
      /* 字体 */
      fontFamily: "",
      /* 位置 */
      position: "",

      /*  */
      measureConfig: {
        fontSize: 12,
        text: "",
        width: 0,
        fontFamily: "",
        whiteSpace: false,
      },
    };
  },
  computed: {
    ...mapGetters(["active", "id", "templateList"]),
    comMeasureConfigStyle() {
      var { fontSize, fontFamily, width, whiteSpace } = this.measureConfig;
      return {
        fontSize: fontSize + "px",
        fontFamily,
        width: width + "px",
        whiteSpace: whiteSpace ? "initial" : "nowrap",
      };
    },
  },
  mounted() {
    Array.from({ length: 100 }, (v, i) => i + 1).forEach((item) => {
      this.fontSzieList.push({
        value: 11 + item,
        label: 11 + item + "px",
      });
    });
  },
  methods: {
    /* 获取文本宽高 */
    verify() {
      this.$nextTick(() => {
        var item = getById.call(this, this.id);
        this.fontFamily = this.measureConfig.fontFamily = item.fontFamily;
        this.measureConfig.fontSize = item.fontSize + "px";

        this.measureConfig.text = item.text;
        this.measureConfig.width = item.w + "px";
        this.measureConfig.whiteSpace = item.wrap ? "initial" : "nowrap";

        var measureText = this.$refs.measureText;
        this.fontSize = item.fontSize;
        this.text = item.text;
        this.wrap.value = item.wrap ? "initial" : "nowrap";
        var { width: w, height: h } = measureText.getBoundingClientRect();
        this.setAttr({
          w,
          h,
        });
      });
    },
    setAttr(config) {
      setById.call(this, this.id, config);
    },
  },
  watch: {
    /* 初始化时,将所有值重置回去 */
    id: {
      handler(id) {
        var item = getById.call(this, id);
        /* 解决装饰线 */
        if (item.decoration == "line-through") {
          this.fontStyleList[2].active = true;
        } else if (item.decoration === "underline") {
          this.fontStyleList[1].active = true;
        }
        this.fontStyleList[0].active = item.bold;
        this.fontStyleList[3].active = item.fontStyle;

        /* 测量文字 */
        this.measureConfig.fontSize = item.fontSize;
        this.measureConfig.text = this.text = item.text;
        this.measureConfig.whiteSpace = item.wrap;
        this.measureConfig.width = item.width;

        this.fontSize = item.fontSize;

        this.wrap.value = item.wrap === "nowrap";
        this.position = item.textPosition;
        this.bgcolor = item.bgcolor;
        this.textColor = item.textColor;
        console.log(item.text);
        this.text = item.text;
      },
      immediate: true,
    },
    fontSize(fontSize) {
      this.setAttr({
        fontSize,
      });
    },
    /* 文字颜色 */
    textColor(color) {
      this.setAttr({
        textColor: color,
      });
    },
    fontFamily(fontFamily) {
      this.setAttr({
        fontFamily,
      });
    },
    bgcolor(color) {
      let textColor = "";
      if (color === "black") {
        textColor = "white";
      }
      this.setAttr({
        bgcolor: color,
        textColor,
      });
    },
    "wrap.value"(value) {
      this.setAttr({
        wrap: value,
      });
    },
    text(text) {
      this.setAttr({ text });
    },
    /* 字体位置 */
    position(position) {
      this.setAttr({
        textPosition: position,
      });
    },
  },
};
</script>

<style lang="scss" scoped>
.font-style {
  background-color: #333;
  border-radius: 5px;
}
ul {
  min-height: 30px;
}
li {
  border-radius: 3px;
  min-width: 24px;
  min-height: 24px;
}
li.active {
  background-color: #999;
}
.measure-text {
  display: inline;
  position: fixed;
  opacity: 0;
  // background-color: black;
  // top: 0;z-index: 10000;
}
::v-deep .el-input input {
  border-top: none !important;
  border-left: none;
  border-right: none;
  border-radius: 0px;
  text-align: center;
  color: #666;
  font-size: 12px;
  height: 30px;
  line-height: 30px;
}
</style>