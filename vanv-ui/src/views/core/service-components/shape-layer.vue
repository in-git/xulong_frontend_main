<template>
  <div>
    <ul v-if="templateList.length > 0">
      <draggable
        v-model="comTemplateList"
        group="people"
        @start="start"
        @end="end"
      >
        <li
          class="px-4 py-2 mb-2 flex justify-between align-center"
          @mouseenter="mouseenter(item)"
          @mouseleave="mouseleave"
          v-for="item in comTemplateList"
          :key="item.id"
          :id="`id-${item.id}`"
        >
          <div>{{ item.desc }} {{ item.z }}--{{ maxIndex }}</div>
          <div>
            <el-button type="text" size="mini" @click="down(item)">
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
      </draggable>
    </ul>
    <empty v-else />
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import empty from "../components/empty.vue";
import { clearActive, setActive, setId, setTemplateList } from "../mixin/store";
import { getMaxZIndex, getMinIndex } from "../mixin/store.utils";
import draggable from "vuedraggable";
export default {
  components: { empty, draggable },
  computed: {
    ...mapGetters(["templateList"]),
    comTemplateList: {
      get() {
        return this.templateList;
      },
      set(value) {
        setTemplateList.call(this, value);
      },
    },
  },
  data() {
    return {
      maxIndex: 1,
      startId: null,
    };
  },
  mounted() {
    let maxIndex = getMaxZIndex.call(this);
    this.maxIndex = !maxIndex ? 1 : maxIndex;
    console.log(this.maxIndex);
  },
  methods: {
    start({ item }) {
      this.startId = item.id;
    },
    end({ item }) {
      var endId = item.id;
      console.log(endId);
    },
    up(item) {
      var maxIndex = getMaxZIndex.call(this);
      item.z = maxIndex + 1;
    },
    mouseenter(item) {
      this.$bus.$emit("isLight", true);
      // setId.call(this, item.id);
    },
    down(item) {
      var minIndex = getMinIndex.call(this);
      console.log(minIndex);
    },
    mouseleave() {
      this.$bus.$emit("isLight", false);
      // setId.call(this,null)
    },
  },
};
</script>

<style lang="scss" scoped>
li {
  background-color: #f8f8f8;
  border-radius: 5px;
}
</style>