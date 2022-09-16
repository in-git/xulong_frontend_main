<template>
  <div>
    <!-- 折叠面板 -->
    <config-collapse
      :title="'字体配置'"
      :active="collapse.baseConfig"
      @toggle="collapse.baseConfig = !collapse.baseConfig"
    >
      <config-panel title="文字内容" align="center">
        <el-input v-model="text" />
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
        <ul class="flex justify-between font-style py-1 px-4">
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

    <el-divider></el-divider>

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
          :active="textPosition"
        ></flex-position>
      </config-panel>
    </config-collapse>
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

      collapse: {
        baseConfig: true,
        position: false,
      },

      /* 自动计算宽高 */
      autoWH: {
        w: 0,
        h: 0,
        run: true,
        value: true,
        list: booleanList,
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
      textPosition: "flex-q",
    };
  },
  computed: {
    ...mapGetters(["active", "id", "templateList"]),
  },
  mounted() {
    Array.from({ length: 21 }, (v, i) => i + 1).forEach((item) => {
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
      var div = document.createElement("div");
      div.style.fontFamily = item.fontFamily;
      div.style.display = "inlne";
      div.style.fontSize = item.fontSize + "px";
      div.style.opacity = 0;
      div.style.position = "fixed";
      div.innerText = item.text;
      div.width = item.w + "px";
      div.height = item.text + "px";
      div.style.whiteSpace = item.wrap ? "initial" : "nowrap";
      document.body.append(div);
      var { width: w, height: h } = div.getBoundingClientRect();
      this.setAttr({
        w,
        h,
      });
      document.body.removeChild(div);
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

        this.fontSize = item.fontSize;
        this.bgcolor = item.bgcolor;
        this.textColor = item.textColor;
        this.text = item.text;
        this.wrap.value = item.wrap;
        this.verify();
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
      console.log(value);
      this.setAttr({
        wrap: value,
      });
    },
    text(text) {
      this.setAttr({
        text,
      });
    },
    /* 字体位置 */
    position(position){
      console.log(position);
      this.textPosition=position
      this.setAttr({
        textPosition:position
      })
    }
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

::v-deep .el-input input {
  border-top: none !important;
  border-left: none;
  border-right: none;
  border-radius: 0px;
  text-align: center;
}
</style>