<template>
  <div>
    <div v-if="!showConfig">
      <empty :desc="t['请将图片拖入中间的主窗体']"></empty>
    </div>
    <div v-else>
      <ConfigPanel :title="t['图形配置']">
        <el-tooltip
          effect="dark"
          :content="t['删除图片和缓存,不删组件']"
          placement="right"
        >
          <el-button
            circle
            type="danger"
            @click="deleteImageSrc"
            size="mini"
            icon="el-icon-delete"
          ></el-button>
        </el-tooltip>
      </ConfigPanel>

      <config-panel :title="t['是否抖动']" :inline="true">
        <el-switch
          v-model="keep"
          :active-text="t['抖动']"
          :inactive-text="t['不抖动']"
        ></el-switch>
      </config-panel>
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import { getById } from "../../mixin/store.utils";
import empty from "../../components/empty.vue";
import ConfigPanel from "../../components/config-panel.vue";
import { closeImageBox, showImageBox } from "../../mixin/addon.store";
import { dithered } from "@/api/tool/image";
import { downloadFile, copyText } from "@/utils";
import SliderSwitch from "../../components/slider-switch.vue";
export default {
  components: { empty, ConfigPanel, SliderSwitch },
  computed: {
    ...mapGetters(["id", "templateList"]),
  },
  data() {
    return {
      showConfig: false,
      filterType: "",
      sourceImage: "",
      base64: "",
      t: null,
      tc: null,
      keep: false,
    };
  },
  mounted() {
    var currentObject = getById.call(this, this.id);
    if (!currentObject) return;
    this.showConfig = true;
  },
  created() {
    this.t = this.$t("模板模块");
    this.tc = this.$t("公共模块");
  },
  methods: {
    /* 删除图片，不删组件 */
    deleteImageSrc() {
      this.showConfig = false;
      var currentObject = getById.call(this, this.id);
      currentObject.src = "";
    },
  },
  destroyed() {
    this.$bus.$off("upload", this.uploadFinished);
  },
  watch: {
    id: {
      handler() {
        this.showConfig = true;
      },
      immediate: true,
    },
    keep() {
      var currentObject = getById.call(this, this.id);
      currentObject.keep = this.keep ? 0 : 1;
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
}
</style>
