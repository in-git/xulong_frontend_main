<template>
  <div>
    <div class="text-bold">基础配置</div>
    <div class="flex py-4 align-center">
      <div class="flex-1">背景颜色</div>
      <div class="flex-2">
        <color-picker :color.sync="color" :active="color"></color-picker>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import ColorPicker from "../../components/color-picker.vue";
import { colorList, getObjectByValue } from "../../data/color";

export default {
  name: "shape-rect",
  computed: {
    ...mapGetters(["active", "id"]),
  },
  components: {
    ColorPicker,
  },
  data() {
    return {
      color: "",
    };
  },
  mounted() {
    this.color =  getObjectByValue(this.active.bgcolor);
  },
  watch: {
    color(value) {
      console.log("value", value);
    },
  },
};
</script>

<style>
</style>