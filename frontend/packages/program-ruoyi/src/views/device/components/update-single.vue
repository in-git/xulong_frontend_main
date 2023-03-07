<template>
  <div class="gc-4 upload">
    <div class="flex-1">
      <h4 class="mb-4">已经选中的价签</h4>
      <el-table :data="selectList" height="400">
        <el-table-column fixed prop="tagId" label="价签ID"> </el-table-column>
        <el-table-column prop="stationNum" label="基站"> </el-table-column>
        <el-table-column prop="resolutionDesc" label="尺寸"> </el-table-column>
      </el-table>
    </div>
    <div>
      <el-button type="primary" class="w-100" @click="upload">上传</el-button>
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
    console.log(this.selectList);
    this.t = this.$t("绑定下发");
  },
  methods: {
    upload() {
      upgrade({
        tags: this.selectList.map((item) => item.tagId),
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
