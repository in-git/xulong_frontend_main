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
          v-model="currentObject.qrConfig.text"
          :placeholder="t['输入二维码文本']"
        ></el-input>
      </config-panel>
      <config-panel :title="t['背景颜色']">
        <color-picker
          :color.sync="currentObject.qrConfig.bgcolor"
          :active="currentObject.qrConfig.bgcolor"
        ></color-picker>
      </config-panel>
      <config-panel :title="t['线条颜色']">
        <color-picker
          :color.sync="currentObject.qrConfig.textColor"
          :active="currentObject.qrConfig.textColor"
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
import { getById } from "../../mixin/store.utils";
import { previewQrCode } from "@/api/template/template";
let time = null;
export default {
  components: { empty, ConfigCollapse, ConfigPanel, ColorPicker },
  data() {
    return {
      currentObject: {
        qrConfig: {},
      },
      panel: true,
      t: null,
      tc: null,
    };
  },
  created() {
    this.t = this.$t("模板模块");
    this.tc = this.$t("公共模块");
    this.currentObject = getById.call(this, this.id);
  },
  watch: {
    "currentObject.qrConfig": {
      handler() {
        if (!this.currentObject.qrConfig) {
          return;
        }
        clearTimeout(time);
        time = setTimeout(() => {
          this.previewQrCode();
        }, 500);
      },
      deep: true,
    },
  },
  computed: {
    ...mapGetters(["id", "templateList"]),
  },
  methods: {
    previewQrCode() {
      const func = () => {
        var t = Date.now();
        console.log(t == time);
        previewQrCode(this.currentObject.qrConfig).then((res) => {
          this.currentObject.preview = res.data;
        });
      };

      func();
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
}
</style>
