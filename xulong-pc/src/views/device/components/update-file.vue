<template>
  <div class="container">
    <div v-if="!currentId">
      <h4 class="my-4">点击选择尺寸</h4>
      <el-table :data="list" @cell-click="cellClick">
        <el-table-column prop="description" label="尺寸" width="180">
        </el-table-column>
        <el-table-column prop="scale" label="缩放倍率" width="180">
        </el-table-column>
        <el-table-column prop="width" label="宽度"> </el-table-column>
      </el-table>
    </div>

    <div v-else-if="!version" class="flex flex-col gr-4">
      <h4>
        <el-button type="text" size="mini" @click="currentId = ''"
          >返回
        </el-button>
        选择版本号
      </h4>
      <div class="flex gc-2 justify-between">
        <el-input-number v-model="temp.v1"></el-input-number>
        <el-input-number v-model="temp.v2"></el-input-number>
        <el-input-number v-model="temp.v3"></el-input-number>
      </div>
      <div>
        <span>预览</span>
        <span class="ml-4 text-primary">{{ comVersion }}</span>
      </div>
      <el-button @click="setVersion">确定</el-button>
    </div>

    <div v-else="currentId && version">
      <el-button type="text" size="mini" @click="version = ''"
        >返回
      </el-button>
      <FileUpload
        path="/firmware/firmware/upload"
        :data="{ version, id: currentId }"
        :fileType="['bin']"
        @input="end"
      ></FileUpload>
    </div>
  </div>
</template>

<script>
import FileUpload from "@/components/FileUpload/index.vue";
import { listResolution } from "@/api/resolution/resolution";
export default {
  data() {
    return {
      list: [],
      currentId: "",
      version: "",
      temp: {
        v1: 0,
        v2: 0,
        v3: 0,
      },
    };
  },
  mounted() {
    listResolution().then((res) => {
      this.list = res.rows;
    });
  },
  methods: {
    cellClick(row) {
      this.currentId = row.resolutionId;
    },
    setVersion() {
      this.version = JSON.parse(
        JSON.stringify([this.temp.v1, this.temp.v2, this.temp.v3])
      ).join(".");
    },
    end() {
      this.$emit("onSuccess", true);
    },
  },
  components: {
    FileUpload,
  },
  computed: {
    comVersion() {
      // return [String(this.temp.v1),String(this.temp.v2),String(this.temp.v3)].join(".")

      return [this.temp.v1, this.temp.v2, this.temp.v3]
        .map((item) => item.toString())
        .join(".");
    },
  },
};
</script>

<style lang="scss" scoped>
.container {
  min-height: 300px;
}
</style>
