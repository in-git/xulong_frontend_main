<template>
  <div>
    <config-collapse
      title="专有配置"
      :active="panel.base"
      @toggle="panel.base = !panel.base"
      class="mb-4"
    >
      <config-panel title="背景颜色">
        <color-picker :color.sync="bgcolor" :active="bgcolor"></color-picker>
      </config-panel>

      <config-panel title="是否有边框">
        <slider-switch
          :list="booleanList"
          :active.sync="hasBorder"
        ></slider-switch>
      </config-panel>
    </config-collapse>

    <!-- 文本配置 -->
    <!-- <config-collapse
      title="文本配置"
      :active="panel.text"
      @toggle="panel.text = !panel.text"
    >
      <config-panel title="文字位置" :align="'top'">
        <flex-position :position.sync="position" :active="position" />
      </config-panel>
    </config-collapse> -->
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import ColorPicker from "../../components/color-picker.vue";
import ConfigCollapse from "../../components/config-collapse.vue";
import ConfigPanel from "../../components/config-panel.vue";
import FlexPosition from "../../components/flex-position.vue";
import SliderSwitch from "../../components/slider-switch.vue";
import { booleanList } from "../../data/common";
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
      /* 背景颜色 */
      bgcolor: "",
      /* 是否有边框 */
      hasBorder: undefined,
      booleanList,
      /* 显示下拉 */
      showPanel: false,
      /* 文本位置 */
      position: "",
      panel: {
        base: true,
        text: false,
      },
    };
  },
  mounted() {
    var currentObject = getById.call(this, this.id);
    this.bgcolor = currentObject.bgcolor;
    this.hasBorder = currentObject.hasBorder;
  },
  watch: {
    bgcolor(value) {
      var color = "black";
      if (value === "black" || value === "red") {
        color = "white";
      }
      setById.call(this, this.id, {
        bgcolor: value,
        textColor: color,
      });
    },
    hasBorder(value) {
      setById.call(this, this.id, {
        hasBorder: value,
      });
    },
  },
};
</script>

<style>
</style>