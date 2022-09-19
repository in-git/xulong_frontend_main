<template>
  <div>
    <ul v-if="templateList.length > 0">
      <li
        class="px-4 py-2 mb-2 flex justify-between align-center"
        @mouseenter="mouseenter(item)"
        @mouseleave="mouseleave(item)"
        v-for="item in comTemplateList"
        :key="item.z"
        :id="`id-${item.id}`"
      >
        <div>{{ item.desc }} {{ item.z }}</div>
        <div>
          <el-button type="text" size="mini" @click="deleteItem(item)">
            <i class="el-icon-delete"></i>
          </el-button>
          <el-button
            type="text"
            size="mini"
            @click="down(item)"
            :disabled="!isCollide(item)"
          >
            <i class="el-icon-sort-down"></i>
          </el-button>
          <el-button
            type="text"
            size="mini"
            @click="up(item)"
            :disabled="!isCollide(item)"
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
import { deleteById, setTemplateList } from "../mixin/store";
import { findItemBydIndex, getCollide, swapIndex } from "../mixin/store.utils";
import { collide, swap } from "../mixin/utils";
export default {
  components: { empty },
  computed: {
    ...mapGetters(["templateList"]),
    comTemplateList() {
      return this.templateList;
    },
  },
  data() {
    return {};
  },
  methods: {
    isCollide(item) {
      let res = false;
      this.templateList.filter((node) => {
        if (node == item) return;
        if (collide(item, node)) {
          res = true;
          return;
        }
      });
      return res;
    },
    deleteItem(item) {
      deleteById.call(this, item.id);
    },
    up(item) {
      var list = getCollide.call(this, item);
      var maxIndex = Math.max(...list);
      swapIndex.call(this, item.z, maxIndex);
      var target = findItemBydIndex.call(this, maxIndex);
      console.log(target, item);
      if (!target) return;
      let temp = item.z;
      item.z = target.z;
      target.z = temp;
      console.log(item.z);
    },

    mouseenter(item) {
      item.isActive = true;
    },
    down(item) {
      var list = getCollide.call(this, item);
      swapIndex.call(this, item.z, Math.min(...list));
    },
    mouseleave(item) {
      item.isActive = false;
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
ul {
  height: 100%;
  overflow-y: scroll;
  max-height: 870px;
  &::-webkit-scrollbar {
    display: none;
  }
}
</style>