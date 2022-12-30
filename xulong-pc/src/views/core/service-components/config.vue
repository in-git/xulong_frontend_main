<template>
  <div class="core-config">
    <div class="_config_nav_ flex justify-between">
      <div
        v-for="(v, k) in navList"
        :key="k"
        class="text-nowrap cursor-pointer flex-1 text-center g-1"
        :class="{ active: k == configPageType }"
        @click="setPage(k)"
      >
        {{ t[v] }}
      </div>
    </div>
    <!--  -->
    <div class="py-4">
      <div v-show="configPageType == 0">
        <template-config></template-config>
      </div>
      <div v-show="configPageType == 1">
        <config-container></config-container>
      </div>
      <div v-show="configPageType == 2">
        <shape-layer></shape-layer>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import { setPageType } from "../mixin/addon.store";
import configContainer from "./config-container.vue";
import templateConfig from "./template-config.vue";
import ShapeLayer from "./shape-layer.vue";
export default {
  components: { configContainer, ShapeLayer, templateConfig },
  data() {
    return {
      navList: ["模板属性", "属性配置", "图层配置"],
      active: 0,
      t: undefined,
    };
  },
  computed: {
    ...mapGetters(["configPageType"]),
  },
  methods: {
    setPage(type) {
      setPageType.call(this, type);
    },
  },
  created() {
    this.t = this.$t("模板模块");
  },
};
</script>

<style lang="scss" scoped>
$nav-height: 50px;
.core-config {
  $ww: 300px;
  width: $ww;
  min-width: $ww;
  background-color: white;
}
._config_nav_ {
  height: $nav-height;
  line-height: $nav-height;
  box-shadow: 0px 4px 4px #00000008;
  .active {
    color: var(--primary) !important;
    border-bottom: 2px solid var(--primary) !important;
  }
}
</style>
