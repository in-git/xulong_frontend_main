<template>
  <div>
    <config-collapse
      :title="t['专有配置']"
      :active="panel"
      @toggle="panel = !panel"
      class="mb-4"
    >
      <config-panel :title="t['背景颜色']">
        <color-picker
          :color.sync="currentObject.bgcolor"
          :active="currentObject.bgcolor"
        ></color-picker>
      </config-panel>

      <config-panel :title="t['是否有边框']">
        <slider-switch
          :list="booleanList"
          :active.sync="currentObject.hasBorder"
        ></slider-switch>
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
import { booleanList } from "../../data/common";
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
      currentObject: null,
      booleanList,
      /* 显示下拉 */
      showPanel: false,
      /* 文本位置 */
      panel: false,
    };
  },
  created() {
    this.t = this.$t("模板模块");
    this.currentObject = getById.call(this, this.id);
  },
};
</script>

<style></style>
