<template>
  <div class="gc-4 upload flex">
    <div class="flex-1">
      <h4 class="mb-4">已经选中的价签</h4>
      <el-table :data="selectList" height="400">
        <el-table-column fixed prop="tagCode" label="价签ID"> </el-table-column>
        <el-table-column prop="stationNum" label="基站"> </el-table-column>
        <el-table-column prop="resolutionDesc" label="尺寸"> </el-table-column>
      </el-table>
    </div>
    <div style="width: 300px">
      <h4 class="my-2">输入版本号</h4>
      <div class="flex gc-2 align-center">
        <el-input-number
          size="mini"
          maxlength="1"
          v-model="v1"
        ></el-input-number>
        <el-input-number
          size="mini"
          maxlength="1"
          v-model="v2"
        ></el-input-number>
        <el-input-number
          size="mini"
          maxlength="1"
          v-model="v3"
        ></el-input-number>
      </div>
      <div class="my-4">预览 {{ v1 }}. {{ v2 }}.{{ v3 }}</div>
      <div>
        <el-button type="primary" class="w-100" @click="upload">上传</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import FileUpload from "@/components/FileUpload/index.vue";
import { upgrade } from "../../../api/priceTag/priceTag";
export default {
  components: { FileUpload },
  data() {
    return {
      t: null,
      v1: 0,
      v2: 0,
      v3: 0,
      file: null,
    };
  },
  props: ["selectList", "show"],
  created() {
    this.t = this.$t("绑定下发");
  },
  methods: {
    upload() {
      upgrade({
        tags: this.selectList.map((item) => item.tagCode),
        type: [this.v1, this.v2, this.v3].join("."),
      })
        .then((res) => {
          this.$message.success("成功上传", res);
          this.$emit("onClose");
        })
        .catch((err) => {
          console.log(err);
        });
    },
    getFile() {
      console.log("get");
    },
  },

  computed: {
    type: function () {
      return [this.v1, this.v2, this.v3].join(".");
    },
  },
};
</script>
<style lang="scss" scoped>
.file-area {
  width: 100%;
  height: 100px;
  position: relative;

  background-color: #f8f8f8;
  input {
    top: 0;
    left: 0;
    z-index: 10;
    width: 100%;
    height: 100%;
    position: absolute;
    opacity: 0;
    cursor: pointer;
  }
}
.upload {
  width: 100%;
  overflow-x: scroll;
  background-color: white;
}
</style>
