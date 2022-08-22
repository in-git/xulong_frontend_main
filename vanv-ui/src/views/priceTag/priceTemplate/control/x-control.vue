<template>
  <div class="h-100">
    <div class="d-flex text-center position-relative x-nav pb-2 pt-3 mb-4">
      <div
        class="flex-1"
        @click="activeIndex = k"
        v-for="(v, k) in navList"
        :key="k"
      >
        <v-btn :active="activeIndex === k" v-text="v"></v-btn>
      </div>
    </div>
    <div v-show="activeIndex === 0" class="tab-items">
      <!-- 基础模板信息 -->
      <template-config></template-config>
    </div>
    <div v-show="activeIndex === 1" class="tab-items">
      <!-- 配置信息 -->
      <child-config></child-config>
    </div>
    <div v-show="activeIndex === 2" class="tab-items">
      <!--  图层信息  -->
      <child-layer></child-layer>
    </div>
    <!--  -->
  </div>
</template>

<script>
import vBtn from "../component/v-btn.vue";
import { mapActions, mapGetters } from "vuex";
import ChildConfig from "./child-config.vue";
import TemplateConfig from "./template-config.vue";
import ChildLayer from "./child-layer.vue";
import storeMixin from "../mixin/store.mixin";

export default {
  data() {
    return {
      activeIndex: 0,
      navList: ["模板配置", "属性配置" /* , "图层配置" */],
    };
  },
  components: {
    vBtn,
    ChildConfig,
    ChildLayer,
    TemplateConfig,
  },
  async mounted() {
    await this.$store.dispatch("template/tagResolution");
    await this.$store.dispatch("template/tagColor");
  },
  mixins: [storeMixin],
  computed: {
    ...mapActions("template", ["tagResolution"]),
    ...mapGetters(["activeObject"]),
  },
  watch: {
    activeObject() {
      this.activeIndex = 1;
    },
  },
};
</script>

<style lang="scss" scoped>
.flex-1 {
  flex: 1;
}
.text-14 {
  font-size: 14px;
}

.tab-items {
  height: calc(100% - 60px);
}
.x-nav {
  border-radius: var(--border-radius);
  box-shadow: 0px 4px 4px #74747414;
}
</style>
