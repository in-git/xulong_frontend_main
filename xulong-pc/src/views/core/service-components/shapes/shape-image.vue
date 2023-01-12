<template>
  <div>
    <div v-if="!showConfig">
      <empty :desc="t['请将图片拖入中间的主窗体']"></empty>
    </div>
    <div v-else>
      <ConfigPanel :title="t['图形配置']">
        <el-switch
          v-model="comparison"
          :active-text="t['算法优化']"
          :inactive-text="t['原图']"
        >
        </el-switch>
      </ConfigPanel>

      <ConfigPanel :title="tc['操作']">
        <el-tooltip :content="t['下载优化图']" placement="right">
          <el-button
            size="mini"
            icon="el-icon-download"
            circle
            type="primary"
            @click="downloadDitheredSrc"
          ></el-button>
        </el-tooltip>
        <el-tooltip :content="t['复制BASE64']" placement="right">
          <el-button
            size="mini"
            icon="el-icon-camera-solid"
            circle
            @click="copyBase64"
          ></el-button>
        </el-tooltip>
        <el-tooltip :content="t['下载原图']" placement="bottom">
          <el-button
            size="mini"
            icon="el-icon-download"
            circle
            @click="downloadSrouceImage"
          ></el-button>
        </el-tooltip>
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

      <ConfigPanel :title="t['本地转换']">
        <el-tooltip :content="t['仅本地预览']">
          <el-button size="mini" type="text" @click="toBlack">
            {{ tc["黑白"] }}
          </el-button>
        </el-tooltip>
        <el-button size="mini" @click="resetImage">{{ t["原图"] }}</el-button>
      </ConfigPanel>
    </div>
    <ConfigPanel :title="t['图库']">
      <el-button size="mini" type="primary" @click="showImageBox">
        {{ t["打开图库"] }}
      </el-button>
    </ConfigPanel>
    <ConfigPanel title="base64" :align="'top'">
      <div>
        <el-input
          type="textarea"
          :placeholder="t['请输入内容']"
          :autosize="{ minRows: 2, maxRows: 4 }"
          v-model="base64"
        >
        </el-input>
      </div>
      <el-button class="mt-2" @click="toImage">{{ t["转换"] }}</el-button>
    </ConfigPanel>

    <canvas id="image-canvas" hidden></canvas>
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

    /* 当文件上传上来的时候 */
    this.$bus.$on("upload", () => {
      var currentObject = getById.call(this, this.id);
      if (!currentObject.cache) return;
      currentObject.cache.source = currentObject.src;
      this.showConfig = true;
      this.comparison = false;
    });
  },
  created() {
    this.t = this.$t("模板模块");
    this.tc = this.$t("公共模块");
  },
  methods: {
    /* 复制base64 */
    copyBase64() {
      var currentObject = getById.call(this, this.id);
      copyText(currentObject.src);
      this.$message.success("成功复制base64");
    },
    /* base64转图片 */
    toImage() {
      var currentObject = getById.call(this, this.id);
      currentObject.src = this.base64;
      this.showConfig = !this.showConfig;
    },
    /* 复原图片 */
    resetImage() {
      var currentObject = getById.call(this, this.id);
      currentObject.src = currentObject.cache.source;
      this.comparison = false;
    },
    /* 转成黑白 */
    toBlack() {
      var currentObject = getById.call(this, this.id);
      var canvas = document.getElementById("image-canvas");
      var image = new Image();
      image.src = currentObject.src;
      const ctx = canvas.getContext("2d");
      image.onload = () => {
        canvas.width = image.width;
        canvas.height = image.height;
        ctx.drawImage(image, 0, 0);
        var imageData = ctx.getImageData(0, 0, image.width, image.height);
        var data = imageData.data;
        for (let i = 0; i < data.length; i += 4) {
          let r = data[i];
          let g = data[i + 1];
          let b = data[i + 2];

          let gray = (r + g + b) / 3;
          if (gray < 100 && r < 100 && r + g + b < 200) {
            data[i] = 0;
            data[i + 1] = 0;
            data[i + 2] = 0;
            if (Math.random() > 0.999) {
              data[i] = 255;
              data[i + 1] = 255;
              data[i + 2] = 255;
            }
          } else {
            data[i] = 255;
            data[i + 1] = 255;
            data[i + 2] = 255;
            if (Math.random() > 0.99) {
              data[i] = 0;
              data[i + 1] = 0;
              data[i + 2] = 0;
            }
          }
        }
        ctx.putImageData(imageData, 0, 0);
        var base64 = canvas.toDataURL("image/png", 1);
        currentObject.src = base64;
        currentObject.cache.wbImage = base64;
      };
    },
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
      if (!currentObject.cache.ditheredSrc) {
        this.$message.warning("当前没有存储优化图");
        return;
      }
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
          this.$message.success("优化成功");
        });
      } else {
        this.resetImage();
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
