<template>
  <div>
    <config-collapse
      :title="t['专有配置']"
      :active="panel.exclusive"
      @toggle="panel.exclusive = !panel.exclusive"
      class="mb-4"
    >
      <config-panel :title="t['文本']">
        <el-input
          v-model="config.text"
          :placeholder="t['输入二维码文本']"
        ></el-input>
      </config-panel>
      <config-panel :title="t['背景颜色']">
        <color-picker
          :color.sync="config.bgcolor"
          :active="config.bgcolor"
        ></color-picker>
      </config-panel>
      <config-panel :title="t['线条颜色']">
        <color-picker
          :color.sync="config.textColor"
          :active="config.textColor"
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
import { setById } from "../../mixin/store";
import { getById } from "../../mixin/store.utils";
import { previewQrCode } from "@/api/template/template";

export default {
  components: { empty, ConfigCollapse, ConfigPanel, ColorPicker },
  data() {
    return {
      config: {
        text: "www.baidu.cn",
        size: 100,
        bgcolor: "white",
        textColor: "black",
        margin: 0,
        errorCorrectionLevel: "H",
      },
      panel: {
        exclusive: true,
      },
      t: null,
      tc: null,
    };
  },
  created() {
    this.t = this.$t("模板模块");
    this.tc = this.$t("公共模块");
  },
  watch: {
    id: {
      handler() {
        const item = getById.call(this, this.id);
        for (const key in this.config) {
          this.config[key] = item.qrConfig[key];
        }
        if (!item.preview) {
          setById.call(this, this.id, {
            lockAspectRatio: true,
            qrConfig: {
              ...this.config,
            },
          });
        }

        this.previewQrCode();
      },
      immediate: true,
    },
    "config.bgcolor"() {
      console.log("run");
      this.previewQrCode();
    },
    "config.textColor"() {
      this.previewQrCode();
    },
    "config.text"() {
      console.log("run");
      this.previewQrCode();
    },
  },
  computed: {
    ...mapGetters(["id", "templateList"]),
  },
  methods: {
    previewQrCode() {
      previewQrCode(this.config).then((res) => {
        setById.call(this, this.id, {
          preview: res.data,
          qrConfig: this.config,
        });
      });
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
