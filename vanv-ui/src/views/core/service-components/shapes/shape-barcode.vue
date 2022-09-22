<template>
  <div>
    <config-collapse
      title="专有配置"
      :active="panel.exclusive"
      @toggle="panel.exclusive = !panel.exclusive"
      class="mb-4"
    >
      <config-panel title="文本">
        <el-input v-model="config.text" placeholder="输入条形码文本"></el-input>
      </config-panel>
      <config-panel title="背景颜色">
        <color-picker
          :color.sync="config.bgcolor"
          :active="config.bgcolor"
        ></color-picker>
      </config-panel>
      <config-panel title="线条颜色">
        <color-picker
          :color.sync="config.lineColor"
          :active="config.lineColor"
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
import { previewBarCode } from "@/api/template/template";
export default {
  components: { empty, ConfigCollapse, ConfigPanel, ColorPicker },
  data() {
    return {
      panel: {
        exclusive: true,
      },
      config: {
        bgcolor: "",
        lineColor: "",
        text: "",
      },
    };
  },
  computed: {
    ...mapGetters(["id"]),
  },
  watch: {
    id: {
      handler() {
        const params = {
          bgcolor: "white",
          showText: true,
          bartext: "abcdefgHIJKLMN",
          lineColor: "black",
          w: 2,
          h: 40,
          maring: 0,
        };
        previewBarCode(params).then((res) => {
          console.log(res);
        });
      },
      immediate: true,
    },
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