<template>
  <div>
    <ul v-if="templateList.length > 0">
      <draggable
        v-model="comTemplateList"
        group="people"
        @start="drag = true"
        @end="drag = false"
      >
        <li
          class="px-4 py-2 mb-2 flex justify-between align-center"
          @mouseenter="mouseenter(item)"
          @mouseleave="mouseleave"
          v-for="(item,key) in comTemplateList"
          :key="key"
        >
          <div>{{ item.desc }} {{ item.z }}</div>
          <div>
            <el-button type="text" size="mini">
              <i class="el-icon-sort-down"></i>
            </el-button>
            <el-button
              type="text"
              size="mini"
              @click="up(item)"
              :disabled="item.z === maxIndex"
            >
              <!-- :disabled="templateList.length === item.z" -->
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
import { getMaxZIndex } from "../mixin/store.utils";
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
    };
  },
  mounted() {
    let maxIndex = getMaxZIndex.call(this);
    this.maxIndex = !maxIndex ? 1 : maxIndex;
    console.log(this.maxIndex);
  },
  methods: {
    up(item) {
      var maxIndex = getMaxZIndex.call(this);
      console.log(maxIndex);
      item.z = maxIndex + 1;
      console.log(item);
    },
    mouseenter(item) {
      console.log("enter",item.id);
      setActive.call(this, item);
      // setId.call(this, item.id);
    },
    mouseleave() {
      setActive.call(this, { id: null });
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