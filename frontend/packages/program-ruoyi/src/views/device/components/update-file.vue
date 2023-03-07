<template>
  <div class="container">
    <div v-if="!currentId">
      <h4 class="my-4">点击选择尺寸</h4>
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
