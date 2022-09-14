<template>
  <div>
    <div class="text-bold">装饰配置</div>
    <ul class="flex justify-between font-style mt-4 py-2 px-4">
      <li
        class="flex align-center cursor-pointer"
        v-for="(v, k) in fontStyleList"
        :key="k"
        @click="v.actions(v)"
        :class="{ active: v.active }"
      >
        <img :src="v.img" width="24px" alt="img" />
      </li>
    </ul>
    <el-divider></el-divider>
    <config-collapse
      :title="'字体配置'"
      :active="isConfigShow"
      @toggle="isConfigShow = !isConfigShow"
    >
      <config-panel title="字体大小" align="bottom">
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
      <config-panel title="字体" align="bottom">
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
    </config-collapse>
    <el-divider></el-divider>
    <config-panel title="文本对齐" align="top">
      <flex-position></flex-position>
    </config-panel>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import ColorPicker from "../../components/color-picker.vue";
import ConfigCollapse from "../../components/config-collapse.vue";
import configPanel from "../../components/config-panel.vue";
import FlexPosition from "../../components/flex-position.vue";
import { bold, setDecoration, setFontStyle } from "../../mixin/font.store";
import { setActive, setById } from "../../mixin/store";
import { getById } from "../../mixin/store.utils";
export default {
  components: { configPanel, ColorPicker, FlexPosition, ConfigCollapse },
  data() {
    return {
      /* 激活字体样式选择 */
      fontStyleList: [
        {
          img: require("../../image/font/b.svg"),
          desc: "加粗",
          active: false,
          actions: (item) => {
            bold.call(this);
            item.active = !item.active;
          },
          keyword: "bold",
        },
        {
          img: require("../../image/font/u.svg"),
          desc: "下划线",
          active: false,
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
          actions: (item) => {
            item.active = !item.active;
            setFontStyle.call(this);
          },
          keyword: "fontStyleList",
        },
      ],
      fontSize: 12,
      fontSzieList: [],
      textColor: "black",
      bgcolor: "white",
      isConfigShow: true,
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
      fontFamily: "默认字体",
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

    var item = getById.call(this, this.id);
    if (typeof item === "object") {
      for (const key in this.$data) {
        if (Object.hasOwnProperty.call(item, key)) {
          this[key] = item[key];
        }
      }
    }
  },
  watch: {
    /* 初始化时,将所有值重置回去 */
    id: {
      handler(id) {
        var item = getById.call(this, id);
        for (const key in this.fontStyleList) {
          var index = this.fontStyleList[key].keyword;
          this.fontStyleList[key].active = item[index];
        }
        this.fontSize = item.fontSize;
      },
      immediate: true,
    },
    fontSize(fontSize) {
      setById.call(this, this.id, {
        fontSize: fontSize,
      });
    },
    /* 文字颜色 */
    textColor(color) {
      setById.call(this, this.id, {
        textColor: color.value,
      });
    },
    fontFamily(fontFamily) {
      setById.call(this, this.id, {
        fontFamily: fontFamily,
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

::v-deep .el-input input {
  border-top: none !important;
  border-left: none;
  border-right: none;
  border-radius: 0px;
  text-align: center;
}
</style>