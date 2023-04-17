<template>
  <div>
    <!-- 折叠面板 -->
    <config-collapse
      :title="t['字体配置']"
      :active="collapse.baseConfig"
      @toggle="collapse.baseConfig = !collapse.baseConfig"
      class="mb-4"
    >
      <config-panel :title="t['文字内容']" align="top">
        <el-input v-model="text" type="textarea" resize="none" />
      </config-panel>
      <div class="flex px-4">
        <config-panel :title="t['大小']" align="center" dense class="mr-4">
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
        <config-panel :title="t['字体']" align="center" dense>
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
      </div>
      <config-panel :title="t['字体颜色']">
        <color-picker
          :color.sync="textColor"
          :active="textColor"
        ></color-picker>
      </config-panel>
      <config-panel :title="t['背景颜色']">
        <color-picker :color.sync="bgcolor" :active="bgcolor"></color-picker>
      </config-panel>

      <config-panel align="center" :title="t['字体装饰']">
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

      <config-panel :title="t['自动宽高']">
        <el-button class="w-100" size="mini" @click="verify">
          {{ t["校准"] }}
        </el-button>
      </config-panel>

      <config-panel :title="t['自动换行']">
        <slider-switch
          :list="wrap.list"
          :active.sync="wrap.value"
        ></slider-switch>
      </config-panel>

      <config-panel :title="t['文本对齐']" align="top" class="mt-2">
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
      t: null,
      tc: null,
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
            if (item?.decoration === "underline") {
              setDecoration.call(this, "line-through");
            } else if (item.decoration === "line-through") {
              setDecoration.call(this, null);
            } else {
              setDecoration.call(this, "line-through");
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
          value: "微软雅黑",
          label: "默认",
        },
        {
          value: "Zfull-GB",
          label: "Zfull-GB",
        },
        {
          value: "Arial",
          label: "Arial",
        },
      ],
      /* 字体 */
      fontFamily: "微软雅黑",
      /* 位置 */
      position: "",

      /*  */
      measureConfig: {
        fontSize: 12,
        text: "",
        fontFamily: "",
        whiteSpace: false,
      },
    };
  },
  computed: {
    ...mapGetters(["active", "id", "templateList"]),
    comMeasureConfigStyle() {
      var { fontSize, fontFamily, whiteSpace } = this.measureConfig;
      return {
        fontSize: fontSize + "px",
        fontFamily,
        whiteSpace: whiteSpace ? "initial" : "nowrap",
      };
    },
  },
  created() {
    this.t = this.$t("模板模块");
    this.tc = this.$t("公共模块");
    Array.from({ length: 200 }, (v, i) => i + 1).forEach((item) => {
      this.fontSzieList.push({
        value: 11 + item,
        label: 11 + item + "px",
      });
    });
  },
  methods: {
    /* 获取文本宽高 */
    verify() {
      var item = getById.call(this, this.id);
      var { fontFamily, fontSize, text } = item;
      this.measureText(fontFamily, fontSize, text);
    },
    measureText(fontFamily, fontSize, text) {
      this.measureConfig.fontFamily = fontFamily;
      this.measureConfig.fontSize = fontSize;
      this.measureConfig.text = text;
      this.$nextTick(() => {
        var measureText = this.$refs.measureText;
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
        var {
          text,
          textPosition,
          bgcolor,
          textColor,
          fontSize,
          wrap,
          bold,
          fontStyle,
        } = item;
        /* 解决装饰线 */
        if (item.decoration == "line-through") {
          this.fontStyleList[2].active = true;
        } else if (item.decoration === "underline") {
          this.fontStyleList[1].active = true;
        }
        this.fontStyleList[0].active = bold;
        this.fontStyleList[3].active = fontStyle !== "normal";

        /* 初始化参数 */
        this.text = text;
        this.fontSize = fontSize;
        this.wrap.value = wrap === "initial";
        this.position = textPosition;
        this.bgcolor = bgcolor;
        this.textColor = textColor;
        this.text = text;
      },
      immediate: true,
    },
    /* 当字体发生改变时 */
    fontSize(fontSize) {
      this.setAttr({
        fontSize,
      });
      // this.verify();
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
      this.setAttr({
        bgcolor: color,
        color,
      });
    },
    "wrap.value"(value) {
      this.setAttr({
        wrap: value,
      });
    },
    text(text) {
      this.setAttr({ text });
      // this.verify();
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
  position: fixed;
  opacity: 0;
  width: fit-content;
  display: inline-block;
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
