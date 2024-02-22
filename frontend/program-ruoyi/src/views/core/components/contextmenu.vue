<template>
  <drag
    :x="contextmenu.x"
    :y="contextmenu.y"
    :style="comStyle"
    v-if="list.length > 0 && contextmenu.show"
  >
    <ul class="_contextmenu_ border-1 bg-white py-2">
      <li
        v-for="(item, key) in list"
        :key="key"
        class="p-2 px-4 flex justify-between align-center"
        @click="item.action(item)"
      >
        <div>
          <!-- <i class="mr-4 text-16" :class="item.icon"></i> -->
          <span v-text="t[item.text]"></span>
        </div>
        <div v-if="item.isChecked">
          <i class="el-icon-check"></i>
        </div>
      </li>
    </ul>
  </drag>
</template>

<script>
import { mapGetters } from "vuex";
import drag from "./drag.vue";
export default {
  components: { drag },
  created() {
    this.t = this.$t("模板模块");
    this.tc = this.$t("公共模块");
  },
  data() {
    return {
      t: undefined,
      tc: undefined,
    };
  },
  props: {
    list: {
      type: Array,
      default: () => [],
    },
    width: {
      type: [String, Number],
      default: () => 130,
    },
  },
  computed: {
    ...mapGetters(["contextmenu"]),
    comStyle() {
      return {
        // width: this.width + "px",
      };
    },
  },
};
</script>

<style lang="scss" scoped>
._contextmenu_ {
  border: 1px solid #eee;
  background-color: #333;
  width: 150px;
  color: #ddd;

  li {
    cursor: pointer;

    &:hover {
      background-color: #409eff;
      color: #eee;
    }
  }
}
</style>
