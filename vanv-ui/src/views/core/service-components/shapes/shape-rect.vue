<template>
  <div>
    <div class="text-bold">基础配置</div>
    <config-panel title="背景颜色">
      <color-picker :color.sync="bgcolor" :active="bgcolor"></color-picker>
    </config-panel>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import ColorPicker from "../../components/color-picker.vue";
import ConfigPanel from "../../components/config-panel.vue";
import { getObjectByValue } from "../../data/color";
import { setById } from "../../mixin/store";

export default {
  name: "shape-rect",
  computed: {
    ...mapGetters(["active", "id"]),
  },
  components: {
    ColorPicker,
    ConfigPanel,
  },
  data() {
    return {
      bgcolor: "",
    };
  },
  mounted() {
    this.bgcolor = getObjectByValue(this.active.bgcolor);
  },
  watch: {
    bgcolor(value) {
      console.log(value);
      setById.call(this, this.id, {
        bgcolor: value.value,
      });
    },
  },
};
</script>

<style>
</style>