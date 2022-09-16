<template>
  <div>
    <div v-if="!showConfig">
      <empty desc="请将图片拖入中间的主窗体"></empty>
    </div>
    <div v-else>显示配置项</div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import { getById } from "../../mixin/store.utils";
import empty from "../../components/empty.vue";
export default {
  components: { empty },
  computed: {
    ...mapGetters(["id", "templateList"]),
  },
  data() {
    return {
      showConfig: false,
    };
  },
  mounted() {
    this.$bus.$on("putImage", this.putImage);
  },
  methods: {
    putImage() {
      this.showConfig = true;
    },
  },
  destroyed() {
    this.$bus.$off("putImage", this.putImage);
  },
  watch: {
    id: {
      handler(id) {
        var currentObject = getById.call(this, this.id);
        if (currentObject.class === "image") {
          this.showConfig = currentObject.src.length > 0;
        }
      },
      immediate: true,
    },
  },
};
</script>

<style>
</style>