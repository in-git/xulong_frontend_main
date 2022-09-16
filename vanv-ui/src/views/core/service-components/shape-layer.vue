<template>
  <div>
    <ul v-if="templateList.length > 0">
      <li
        class="px-4 py-2 mb-2 flex justify-between align-center"
        @mouseenter="mouseenter(item)"
        @mouseleave="mouseleave(item)"
        v-for="(item, k) in comTemplateList"
        :key="k"
        :id="`id-${item.id}`"
      >
        <div>{{ item.desc }} {{ item.z }}--{{ maxIndex }}</div>
        <div>
          <el-button type="text" size="mini" @click="deleteItem(item)">
            <i class="el-icon-delete"></i>
          </el-button>
          <el-button
            type="text"
            size="mini"
            @click="down(item)"
            :disabled="item.z === minIndex"
          >
            <i class="el-icon-sort-down"></i>
          </el-button>
          <el-button
            type="text"
            size="mini"
            @click="up(item)"
            :disabled="item.z === maxIndex"
          >
            <i class="el-icon-sort-up"> </i>
          </el-button>
        </div>
      </li>
    </ul>
    <empty v-else />
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import empty from "../components/empty.vue";
import { setTemplateList } from "../mixin/store";
import { getMaxZIndex, getMinIndex } from "../mixin/store.utils";
export default {
  components: { empty },
  computed: {
    ...mapGetters(["templateList"]),
    comTemplateList: {
      get() {
        return this.templateList.sort((a, b) => {
          return b.z - a.z;
        });
      },
      set(value) {
        setTemplateList.call(this, value);
      },
    },
  },
  data() {
    return {
      maxIndex: -1,
      startId: null,
      minIndex: -1,
    };
  },
  mounted() {
    this.maxIndex = getMaxZIndex.call(this);
    this.minIndex = getMinIndex.call(this);
  },
  methods: {
    deleteItem(item) {
      
    },
    up(item) {
      var maxIndex = getMaxZIndex.call(this);
      item.z = maxIndex + 1;
      this.maxIndex = getMaxZIndex.call(this);
    },
    mouseenter(item) {
      item.isActive = true;
      // setId.call(this, item.id);
    },
    down(item) {
      this.minIndex = item.z = getMinIndex.call(this);
    },
    mouseleave(item) {
      item.isActive = false;
      // setId.call(this,null)
    },
  },
  watch: {},
};
</script>

<style lang="scss" scoped>
li {
  background-color: #f8f8f8;
  border-radius: 5px;
}
</style>