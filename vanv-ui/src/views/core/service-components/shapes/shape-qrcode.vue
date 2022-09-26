<template>
  <div>
    <config-collapse
      title="专有配置"
      :active="panel.exclusive"
      @toggle="panel.exclusive = !panel.exclusive"
      class="mb-4"
    >
      <config-panel title="文本">
        <el-input v-model="config.text" placeholder="输入二维码文本"></el-input>
      </config-panel>
      <config-panel title="背景颜色">
        <color-picker
          :color.sync="config.background"
          :active="config.background"
        ></color-picker>
      </config-panel>
      <config-panel title="线条颜色">
        <color-picker
          :color.sync="config.foreground"
          :active="config.foreground"
        ></color-picker>
      </config-panel>
    </config-collapse>
  </div>
</template>

<script>
import { previewQrCode } from "@/api/template/template";
import { mapGetters } from "vuex";
import ColorPicker from "../../components/color-picker.vue";
import ConfigCollapse from "../../components/config-collapse.vue";
import ConfigPanel from "../../components/config-panel.vue";
import empty from "../../components/empty.vue";
import { setById } from "../../mixin/store";
import { getById } from "../../mixin/store.utils";

export default {
  components: { empty, ConfigCollapse, ConfigPanel, ColorPicker },
  data() {
    return {
      config: {
        text: "www.google.com.cn",
        size: 100,
        bgcolor: "white",
        textColor: "black",
        margin: 0,
        errorCorrectionLevel: "H",
      },
      panel: {
        exclusive: true,
      },
    };
  },
  watch: {
    id: {
      handler() {
        const item = getById.call(this, this.id);
        console.log(item);
        for (const key in this.config) {
          this.config[key] = item.qrConfig[key];
        }
        setById.call(this, this.id, {
          lockAspectRatio: true,
          qrConfig: {
            ...this.config,
          },
        });
        this.previewQrCode();
      },
      immediate: true,
    },
    templateList(value) {
      this.size = value.w;
    },
    "config.bgcolor"() {
      this.previewQrCode();
    },
    "config.textColor"() {
      this.previewQrCode();
    },
    
  },
  computed: {
    ...mapGetters(["id", "templateList"]),
  },
  methods: {
    previewQrCode() {
      console.log(this.config);
      previewQrCode(this.config).then((res) => {
        console.log(res);
        setById.call(this, this.id, {
          preview: res.data,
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