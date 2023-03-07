<template>
  <div>
    <config-collapse
      :title="t['专有配置']"
      :active="panel"
      @toggle="panel = !panel"
      class="mb-4"
    >
      <config-panel :title="t['文本']">
        <el-input
          v-model="currentObject.barcodeConfig.bartext"
          :placeholder="t['输入条形码文本']"
        ></el-input>
      </config-panel>
      <config-panel :title="t['显示文字']">
        <slider-switch
          :list="booleanList"
          :active.sync="currentObject.barcodeConfig.showText"
        >
        </slider-switch>
      </config-panel>
      <config-panel :title="t['背景颜色']">
        <color-picker
          :color.sync="currentObject.barcodeConfig.bgcolor"
          :active="currentObject.barcodeConfig.bgcolor"
        ></color-picker>
      </config-panel>
      <config-panel :title="t['线条颜色']">
        <color-picker
          :color.sync="currentObject.barcodeConfig.lineColor"
          :active="currentObject.barcodeConfig.lineColor"
        ></color-picker>
      </config-panel>
    </config-collapse>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import ColorPicker from "../../components/color-picker.vue";
import ConfigCollapse from "../../components/config-collapse.vue";
import ConfigPanel from "../../components/config-panel.vue";
import empty from "../../components/empty.vue";
import SliderSwitch from "../../components/slider-switch.vue";
import { booleanList } from "../../data/common";
import { getById } from "../../mixin/store.utils";
import { previewBarCode } from "@/api/template/template";
let time = null;
export default {
  components: { empty, ConfigCollapse, ConfigPanel, ColorPicker, SliderSwitch },
  data() {
    return {
      currentObject: null,
      panel: true,
      config: {
        bgcolor: "red",
        showText: true,
        bartext: "text",
        lineColor: "black",
        w: 20,
        h: 40,
        maring: 0,
      },
      booleanList,
      t: undefined,
      tc: undefined,
    };
  },
  computed: {
    ...mapGetters(["id", "templateList"]),
  },
  watch: {
    "currentObject.barcodeConfig": {
      handler() {
        this.preview();
      },
      deep: true,
      immediate: true,
    },
  },
  methods: {
    preview() {
      clearTimeout(time);
      time = setTimeout(() => {

        previewBarCode(this.currentObject.barcodeConfig)
          .then((res) => {

            const img = new Image();
            img.src = res.data;
            this.currentObject.preview = "";
            img.onload = () => {
              this.currentObject.preview = res.data;
              // this.currentObject.w = img.width;
              // this.currentObject.h = img.height;
            };
          })
          .catch((err) => {
            console.log(err);
          });
      },300);
    },
  },
  created() {
    this.t = this.$t("模板模块");
    this.tc = this.$t("公共模块");
    this.currentObject = getById.call(this, this.id);
  },
};
</script>

<style lang="scss" scoped>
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
