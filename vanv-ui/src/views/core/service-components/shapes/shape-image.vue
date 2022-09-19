<template>
  <div>
    <div v-if="!showConfig">
      <empty desc="请将图片拖入中间的主窗体"></empty>
    </div>
    <div v-else>
      <config-panel :title="'滤镜效果'">
        <el-select v-model="filterType" placeholder="请选择">
          <el-option
            v-for="item in filterList"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          >
          </el-option>
        </el-select>
      </config-panel>
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import { getById } from "../../mixin/store.utils";
import empty from "../../components/empty.vue";
import ConfigPanel from "../../components/config-panel.vue";
import Konva from "konva";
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
        {
          label: "黑白1",
          value: "黑白1",
        },
      ],
      konva: {
        stage: undefined,
        layer: undefined,
      },
    };
  },
  mounted() {
    this.$bus.$on("putImage", this.putImage);
    this.$nextTick(() => {
      this.konva.stage = new Konva.Stage({
        container: "canvas",
        width: 100,
        height: 100,
      });
      this.konva.layer = new Konva.Layer();
      this.konva.stage.add(this.konva.layer);
    });
    this.$bus.$on("upload", this.uploadFinished);
  },
  methods: {
    uploadFinished() {
      console.log("run");
      this.showConfig = true;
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
    filterType(type) {
      var { w, h, src } = getById.call(this, this.id);
      var currentObject = getById.call(this, this.id);
      const image = new Image();
      this.konva.stage.size({
        width: w,
        height: h,
      });
      image.onload = () => {
        var yoda = new Konva.Image({
          x: 0,
          y: 0,
          image: image,
          width: w,
          height: h,
        });
        yoda.cache();
        yoda.filters([Konva.Filters.Grayscale]);
        this.konva.layer.add(yoda);
        this.konva.layer.batchDraw();
        currentObject.src = this.konva.stage.toDataURL();
      };
      image.src = src;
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