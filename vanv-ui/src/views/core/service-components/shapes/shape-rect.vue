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
    <config-panel title="文字位置" :align="'top'">
      <flex-position></flex-position>
    </config-panel>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import ColorPicker from "../../components/color-picker.vue";
import ConfigPanel from "../../components/config-panel.vue";
import FlexPosition from "../../components/flex-position.vue";
import SliderSwitch from "../../components/slider-switch.vue";
import {
  getBorderStateByValue,
  getColorItemByValue,
  swithBorderList,
} from "../../data/common";
import { setById } from "../../mixin/store";

export default {
  name: "shape-rect",
  computed: {
    ...mapGetters(["active", "id"]),
  },
  components: {
    ColorPicker,
    ConfigPanel,
    SliderSwitch,
    FlexPosition,
  },
  data() {
    return {
      bgcolor: "",
      hasBorder: {},
      swithBorderList,
    };
  },
  mounted() {
    this.bgcolor = getColorItemByValue(this.active.bgcolor);
    this.hasBorder = getBorderStateByValue(this.active.hasBorder);
  },
  watch: {
    bgcolor(value) {
      setById.call(this, this.id, {
        bgcolor: value.value,
      });
    },
    hasBorder(value) {
      console.log(value, "change");
      setById.call(this, this.id, {
        hasBorder: value.value,
      });
    },
  },
};
</script>

<style>
</style>