<template>
  <div>
    <div v-if="!showConfig">
      <empty desc="请将图片拖入中间的主窗体"></empty>
    </div>
    <div v-else>
      <ConfigPanel title="图形配置">
        <el-checkbox v-model="comparison">
          <span v-if="!comparison">原图</span>
          <span v-else>算法优化图</span>
        </el-checkbox>
      </ConfigPanel>

      <ConfigPanel title="操作">
        <el-tooltip
          class="item"
          effect="dark"
          content="删除图片，不删组件"
          placement="top-start"
        >
          <el-button
            type="danger"
            @click="deleteImageSrc"
            size="mini"
            icon="el-icon-delete"
          ></el-button>
        </el-tooltip>
      </ConfigPanel>
    </div>
    <ConfigPanel title="图库">
      <el-button type="primary" size="mini" @click="showImageBox">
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
    };
  },
  mounted() {},
  methods: {
    /* 删除图片，不删组件 */
    deleteImageSrc() {
      var currentObject = getById.call(this, this.id);
      currentObject.src = "";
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
      console.log("原图对比", value);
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
