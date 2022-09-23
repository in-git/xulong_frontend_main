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
      <config-panel title="显示文字">
        <slider-switch :list="booleanList" :active.sync="config.showText">
        </slider-switch>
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
import { setById } from "../../mixin/store";
import SliderSwitch from "../../components/slider-switch.vue";
import { booleanList } from "../../data/common";
import { getById } from "../../mixin/store.utils";
export default {
  components: { empty, ConfigCollapse, ConfigPanel, ColorPicker, SliderSwitch },
  data() {
    return {
      panel: {
        exclusive: true,
      },
      config: {
        bgcolor: "red",
        showText: true,
        bartext: "text",
        lineColor: "black",
        w: 20,
        h: 40,
        maring: 0,
      },
      booleanList,
    };
  },
  computed: {
    ...mapGetters(["id", "templateList"]),
  },
  watch: {
    id: {
      handler() {
        const item = getById.call(this, this.id);
        for (const key in this.config) {
          this.config[key] = item.barcodeConfig[key];
        }
        
        this.preview();
      },
      immediate: true,
    },
    config: {
      handler() {
        setById.call(this,this.id,{
          barcodeConfig:{
            ...this.config
          }
        })
        this.preview();
      },
      deep: true,
      immediate: false,
    },
  },
  methods: {
    preview() {
      previewBarCode(this.config).then((res) => {
        const img = new Image();
        img.src = res.data;
        console.log("send", res);
        this.clear();
        img.onload = () => {
          console.log(res);
          setById.call(this, this.id, {
            preview: res.data,
            w: img.width,
            h: img.height,
          });
        };
      });
    },
    clear() {
      setById.call(this, this.id, {
        src: "",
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
  height: 30px;
  line-height: 30px;
}
</style>