<template>
  <div>
    <div v-if="!showConfig">
      <empty desc="请将图片拖入中间的主窗体"></empty>
    </div>
    <div v-else>
      <ConfigPanel title="图形配置"> 空 </ConfigPanel>
    </div>
    <el-divider></el-divider>
    <div>
      <ConfigPanel>
        <el-button type="primary" size="mini" @click="showImageBox">
          打开图片管理器
        </el-button>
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
export default {
  components: { empty, ConfigPanel },
  computed: {
    ...mapGetters(["id", "templateList"]),
  },
  data() {
    return {
      showConfig: false,
      filterType: "",
      filterList: [
        {
          label: "黑白",
          value: "黑白",
        },
      ],
    };
  },
  mounted() {},
  methods: {
    uploadFinished() {
      this.showConfig = true;
    },
    showImageBox() {
      showImageBox.call(this);
    },
    closeImageBox() {
      closeImageBox.call(this);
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
