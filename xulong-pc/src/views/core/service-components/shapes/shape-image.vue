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
export default {
  components: { empty, ConfigPanel },
  computed: {
    ...mapGetters(["id", "templateList"]),
  },
  data() {
    return {
      showConfig: false,
      filterType: "",
      /* 原图对比 */
      comparison: false,
      sourceImage: "",
      base64: "",
      t: null,
      tc: null,
    };
  },
  mounted() {
    var currentObject = getById.call(this, this.id);
    if (!currentObject) return;
    currentObject.cache.source = currentObject.src;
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
      currentObject.cache = {
        /* 源地址 */
        source: "",
        /* 优化后的地址 */
        ditheredSrc: "",
        mode: true,
        /* 黑白图 */
        wbImage: "",
      };
    },
  },
  destroyed() {
    this.$bus.$off("upload", this.uploadFinished);
  },
  watch: {
    id: {
      handler() {
        var currentObject = getById.call(this, this.id);
        this.showConfig = currentObject.src.length > 0;
        console.log("currentObject");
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
}
</style>
