<template>
  <div>
    <el-divider content-position="left">
      <span class="text-small">主要配置</span>
    </el-divider>
    <v-item>
      <template #title> 输入文字 </template>
      <el-input
        v-model="textConfig.text"
        class="w-100"
        size="mini"
        placeholder="输入文字"
      ></el-input>
    </v-item>

    <v-item>
      <template #title> 文字颜色 </template>
      <el-select
        v-model="textConfig.textColor"
        placeholder="请选择"
        size="mini"
      >
        <el-option
          v-for="item in options"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        >
        </el-option>
      </el-select>
    </v-item>

    <!-- 选择字体大小 -->

    <v-item>
      <template #title> 字体大小 </template>
      <el-select
        v-model="textConfig.fontSize"
        placeholder="选择字体大小"
        size="mini"
        clear="true"
      >
        <el-option
          v-for="item in fontSizeList"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        >
        </el-option>
      </el-select>
    </v-item>
    <!-- 选择字体 -->

    <v-item>
      <template #title> 字体 </template>
      <el-select
        v-model="textConfig.fontFamily"
        placeholder="选择字体"
        size="mini"
        clear="true"
      >
        <el-option
          v-for="item in fontFamily"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        >
        </el-option>
      </el-select>
    </v-item>

    <!-- 背景颜色 -->

    <v-item>
      <template #title> 背景颜色 </template>
      <div>
        <el-select
          v-model="textConfig.bgcolor"
          placeholder="请选择"
          size="mini"
        >
          <el-option
            v-for="item in options"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          >
          </el-option>
        </el-select>
      </div>
    </v-item>

    <v-item>
      <template #title> 装饰线 </template>
      <div>
        <el-select
          v-model="textConfig.decoration"
          placeholder="请选择"
          size="mini"
        >
          <el-option
            v-for="item in decorationOption"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          >
          </el-option>
        </el-select>
      </div>
    </v-item>

    <!--  -->
    <el-divider content-position="left">
      <span class="text-small">字体对齐</span>
    </el-divider>
    <v-item inline class="mt-2">
      <div>
        <align-picker :active.sync="textConfig.align"></align-picker>
      </div>
    </v-item>
    <el-divider content-position="left">
      <span class="text-small">其他配置</span>
    </el-divider>
    <!-- 加粗 -->

    <div class="rect-wrap px-3 text-small">
      <div class="title mb-3">
        <div class="d-inline-flex align-items-center">
          <span>加粗</span>
          <label class="d-inline-flex align-items-center">
            <input
              class="switch-btn switch-btn-animbg"
              type="checkbox"
              v-model="textConfig.bold"
              checked
            />
          </label>
        </div>
        <el-divider direction="vertical"></el-divider>

        <div class="d-inline-flex align-items-center">
          <span>换行</span>
          <label class="d-inline-flex align-items-center">
            <input
              class="switch-btn switch-btn-animbg"
              type="checkbox"
              v-model="textConfig.wrap"
              checked
            />
          </label>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { fontFamily } from "../../basedata/baseconfig";
import AlignPicker from "../../component/align-picker.vue";
import ColorPicker from "../../component/color-picker.vue";
import storeMixin from "../../mixin/store.mixin";
import { setShapeInfo } from "../../mixin/store.utils";
import { mapGetters } from "vuex";
import VItem from "../../component/v-item.vue";
export default {
  mixins: [storeMixin],
  name: "x-text",
  components: {
    ColorPicker,
    AlignPicker,
    VItem,
  },
  data() {
    return {
      textConfig: {
        textColor: "black",
        text: "普通文字",
        bgcolor: "white",
        align: {},
        fontSize: "12px",
        fontFamily: "思源普通",
        bold: false,
        wrap: false,
        decoration: "none",
      },
      fontSizeList: [],
      fontFamily,
      decorationOption: [
        {
          value: "none",
          label: "普通",
        },
        {
          value: "underline",
          label: "下划线",
        },
        {
          value: "line-through",
          label: "删除线",
        },
        {
          value: "overline",
          label: "顶线",
        },
      ],
      /* 通用颜色属性 */
      options: [
        {
          value: "red",
          label: "红色",
        },
        {
          value: "white",
          label: "白色",
        },
        {
          value: "black",
          label: "黑色",
        },
        {
          value: "transparent",
          label: "透明",
        },
      ],
    };
  },
  watch: {
    "textConfig.textColor"(color) {
      setShapeInfo.call(this, "textColor", color);
    },
    "textConfig.bgcolor"(color) {
      /* 当颜色不为黑色时，将模式设为 其他 */
      setShapeInfo.call(this, "bgcolor", "bg-" + color);
    },
    "textConfig.text"() {
      this.setTextWidth();
    },
    /* 对齐 */
    "textConfig.align"(config) {
      setShapeInfo.call(this, "textPosition", config.class);
    },
    "textConfig.fontSize"(value) {
      setShapeInfo.call(this, "fontSize", value);
    },
    "textConfig.fontFamily"(value) {
      setShapeInfo.call(this, "fontFamily", value);
    },
    "textConfig.bold"(value) {
      setShapeInfo.call(this, "bold", value ? "bold" : "400");
    },
    "textConfig.wrap"(value) {
      setShapeInfo.call(this, "wrap", value ? "unset" : "nowrap");
    },
    "textConfig.decoration"(value) {
      setShapeInfo.call(this, "decoration", value);
    },
    activeObject: {
      handler(config) {
        this.textConfig.text = config.text;
        this.textConfig.fontSize = config.fontSize;
        this.textConfig.fontFamily = config.fontFamily;
        this.textConfig.bold = config.bold === "bold";
        this.textConfig.decoration=config.decoration
      },
      deep: true,
      immediate: true,
    },
  },
  /* 首次加载给字体下拉框赋值 */
  mounted() {
    /* ES6批量生成数组 */
    Array.from({ length: 30 }, (v, k) => k).forEach((num) => {
      this.fontSizeList.push({
        value: num + 12,
        label: num + 12 + "px",
      });
    });
  },
  methods: {
    /* 1.更新文字 */
    setTextWidth() {
      setShapeInfo.call(this, "text", this.textConfig.text);
    },
  },
  computed: {
    ...mapGetters(["activeObject"]),
  },
};
</script>

<style lang="scss" scoped>
.rect-wrap {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.switch-btn {
  cursor: pointer;
  width: 36px;
  height: 18px;
  position: relative;
  border: 1px solid #dfdfdf;
  background-color: #fdfdfd;
  box-shadow: #dfdfdf 0 0 0 0 inset;
  border-radius: 15px;
  background-clip: content-box;
  display: inline-block;
  -webkit-appearance: none;
  user-select: none;
  outline: none;
}
.switch-btn:before {
  content: "";
  width: 15px;
  height: 15px;
  position: absolute;
  top: 0;
  left: 0;
  border-radius: 20px;
  background-color: #fff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.4);
}
.switch-btn:checked {
  border-color: #56b0d4;
  box-shadow: #56b0d4 0 0 0 16px inset;
  background-color: #56b0d4;
}
.switch-btn:checked:before {
  left: 18px;
}
.switch-btn.switch-btn-animbg {
  transition: background-color ease 0.4s;
}
.switch-btn.switch-btn-animbg:before {
  transition: left 0.3s;
}
.switch-btn.switch-btn-animbg:checked {
  box-shadow: #dfdfdf 0 0 0 0 inset;
  background-color: #56b0d4;
  transition: border-color 0.4s, background-color ease 0.4s;
}
.switch-btn.switch-btn-animbg:checked:before {
  transition: left 0.3s;
}
.title {
  white-space: nowrap;
}
</style>
