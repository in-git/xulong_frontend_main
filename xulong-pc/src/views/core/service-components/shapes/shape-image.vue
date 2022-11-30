<template>
  <div>
    <div v-if="!showConfig">
      <empty desc="请将图片拖入中间的主窗体"></empty>
    </div>
    <div v-else>
      <ConfigPanel title="图形配置">
        <el-switch
          v-model="comparison"
          active-text=" 算法优化图"
          inactive-text="原图"
        >
        </el-switch>
      </ConfigPanel>

      <ConfigPanel title="操作">
        <el-tooltip content="下载优化图" placement="top-start">
          <el-button
            size="mini"
            icon="el-icon-download"
            circle
            type="primary"
            @click="downloadDitheredSrc"
          ></el-button>
        </el-tooltip>
        <el-tooltip content="下载原图" placement="top-start">
          <el-button
            size="mini"
            icon="el-icon-download"
            circle
            @click="downloadSrouceImage"
          ></el-button>
        </el-tooltip>
        <el-tooltip
          effect="dark"
          content="删除图片，不删组件"
          placement="top-start"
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
    <ConfigPanel title="图库">
      <el-button size="mini" type="primary" @click="showImageBox">
        打开图库
      </el-button>
    </ConfigPanel>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import { getById } from "../../mixin/store.utils";
import empty from "../../components/empty.vue";
import ConfigPanel from "../../components/config-panel.vue";
import { closeImageBox, showImageBox } from "../../mixin/addon.store";
import { dithered } from "@/api/tool/image";
import { downloadText, downloadFile } from "@/utils";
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
      filterList: [
        {
          label: "黑白",
          value: "黑白",
        },
      ],
      sourceImage: "",
    };
  },
  mounted() {
    var currentObject = getById.call(this, this.id);
    currentObject.cache.source = currentObject.src;
    this.$bus.$on("upload", () => {
      var currentObject = getById.call(this, this.id);
      currentObject.cache.source = currentObject.src;
      this.showConfig = true;
      this.comparison = false;
      currentObject.cache.ditheredSrc = "";
    });
  },
  methods: {
    /* 删除图片，不删组件 */
    deleteImageSrc() {
      var currentObject = getById.call(this, this.id);
      currentObject.src = "";
      this.showConfig = false;
    },
    /* 当上传完成出发 */
    uploadFinished() {
      this.showConfig = true;
    },
    /* 显示图库 */
    showImageBox() {
      showImageBox.call(this);
    },
    /* 关闭图库 */
    closeImageBox() {
      closeImageBox.call(this);
    },
    /* 下载原图 */
    downloadSrouceImage() {
      var currentObject = getById.call(this, this.id);
      downloadFile(currentObject.src, "download.png");
    },
    /* 下载算法优化图 */
    downloadDitheredSrc() {
      var currentObject = getById.call(this, this.id);
      downloadFile(currentObject.cache.ditheredSrc, "download.png");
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
      },
      immediate: true,
    },
    filterType() {
      this.uploadFinished();
    },
    comparison(value) {
      var currentObject = getById.call(this, this.id);
      /* 将源地址src保存下来 */

      /* 爲真 */
      if (value) {
        currentObject.cache.mode = true;
        if (currentObject.cache.ditheredSrc.length > 0) {
          currentObject.src = currentObject.cache.ditheredSrc;
          return;
        }
        dithered({
          str: currentObject.src,
        }).then((res) => {
          currentObject.cache.ditheredSrc = res.data;
          currentObject.src = res.data;
        });
      } else {
        currentObject.src = currentObject.cache.source;
      }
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
