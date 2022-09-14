<template>
  <div>
    <div class="text-bold">基础配置</div>
    <config-panel title="背景颜色">
      <color-picker :color.sync="bgcolor" :active="bgcolor"></color-picker>
    </config-panel>
    <config-panel title="是否有边框">
      <slider-switch
        :list="swithBorderList"
        :active.sync="hasBorder"
      ></slider-switch>
    </config-panel>
    <br />
    <!-- 文本配置 -->
    <config-collapse
      title="文本配置"
      class="mt-5"
      :active="showPanel"
      @toggle="showPanel = !showPanel"
    >
      <config-panel title="文字位置" :align="'top'">
        <flex-position />
      </config-panel>
    </config-collapse>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import ColorPicker from "../../components/color-picker.vue";
import ConfigCollapse from "../../components/config-collapse.vue";
import ConfigPanel from "../../components/config-panel.vue";
import FlexPosition from "../../components/flex-position.vue";
import SliderSwitch from "../../components/slider-switch.vue";
import {
  getBorderStateByValue,
  getColorItemByValue,
  swithBorderList,
} from "../../data/common";
import { setById } from "../../mixin/store";
import { getById } from "../../mixin/store.utils";

export default {
  name: "shape-rect",
  computed: {
    ...mapGetters(["active", "id", "templateList"]),
  },
  components: {
    ColorPicker,
    ConfigPanel,
    SliderSwitch,
    FlexPosition,
    ConfigCollapse,
  },
  data() {
    return {
      bgcolor: "",
      hasBorder: {},
      swithBorderList,
      showPanel: false,
    };
  },
  mounted() {
    var currentObject = getById.call(this, this.id);
    this.bgcolor = getColorItemByValue(currentObject.bgcolor);
    this.hasBorder = getBorderStateByValue(currentObject.hasBorder);
  },
  watch: {
    bgcolor(value) {
      var color = "black";
      if (value.value === "black" || value.value === "red") {
        color = "white";
      }
      setById.call(this, this.id, {
        bgcolor: value.value,
        textColor: color,
      });
    },
    hasBorder(value) {
      console.log("change", value);
      setById.call(this, this.id, {
        hasBorder: value.value,
      });
    },
  },
};
</script>

<style>
</style>