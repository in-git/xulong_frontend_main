<template>
  <div>
    <div class="px-3 py-2 d-flex justify-content-between">
      <span class="text-muted text-small" v-if="mode">使用本地图片</span>
      <span class="text-muted text-small" v-else >使用商品图片</span>
      <el-switch v-model="mode" active-color="#13ce66" inactive-color="#219ebc">
      </el-switch>
    </div>
    <div v-if="mode">
      <el-upload
        drag
        action="https://jsonplaceholder.typicode.com/posts/"
        multiple
        :on-change="change"
        :auto-upload="false"
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">
          将文件拖到此处，或
          <em>点击上传</em>
        </div>
      </el-upload>
    </div>
    <div
      v-else
      class="item px-3 py-2 d-flex justify-content-center align-items-center"
    >
      <i class="el-icon-shopping-bag-1"></i>
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import { imageToBase64 } from "../../mixin/dom";
import { setShapeInfo } from "../../mixin/store.utils";
export default {
  name: "x-image",
  methods: {
    change(file) {
      imageToBase64.call(this, file.raw).then((res) => {
        var image = new Image();
        image.src = res;
        image.onload = () => {
          setShapeInfo.call(this, "src", res);
        };
      });
    },
  },
  data() {
    return {
      mode: false,
    };
  },
  watch: {
    mode(value) {
      setShapeInfo.call(this, "mode", value ? "local" : "goodsImage");
    },
    active() {
      this.mode = this.templateJSON[this.active].mode === "local";
    },
  },
  computed: {
    ...mapGetters(["templateJSON", "active"]),
  },
};
</script>

<style lang="scss" scoped>
::v-deep .el-upload {
  max-width: 300px !important;
}

::v-deep .el-upload--text {
  max-width: 300px !important;
}

::v-deep .el-upload-dragger {
  max-width: 300px !important;
}

.item {
  text-align: center;
  height: 180px;
  border: 1px dashed #cccccc;
}
.el-icon-shopping-bag-1 {
  font-size: 50px;
}
</style>