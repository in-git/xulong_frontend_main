<template>
  <div>
    <ul v-if="templateList.length > 0">
      <li
        class="px-4 mb-2 flex justify-between align-center cursor-pointer"
        @mouseenter="mouseenter(item)"
        @mouseleave="mouseleave(item)"
        @click="comfirm(item)"
        v-for="item in comTemplateList"
        :key="item.z"
        :id="`id-${item.id}`"
        :class="{ active: item.id === id }"
      >
        <div>{{ item.desc }} {{ item.z }}</div>
        <div v-if="item.id === id">
          <!-- 锁定 -->
          <el-button type="text" size="mini" @click="lock(item)">
            <i :class="[item.lock ? 'el-icon-lock' : 'el-icon-unlock']"></i>
          </el-button>

          <!-- 置顶 -->
          <el-button
            type="text"
            size="mini"
            @click="down(item)"
            :disabled="!isCollide(item)"
            v-if="isCollide(item)"
          >
            <i class="el-icon-sort-down"></i>
          </el-button>
          <el-button
            type="text"
            size="mini"
            @click="up(item)"
            :disabled="!isCollide(item)"
            v-if="isCollide(item)"
          >
            <i class="el-icon-sort-up"> </i>
          </el-button>

          <!-- 删除 -->
          <el-button type="text" size="mini" @click="deleteItem(item)">
            <i class="el-icon-delete text-red"></i>
          </el-button>
        </div>
      </li>
    </ul>
    <empty v-else />
  </div>
</template>

<script>
import { setId } from "@/views/priceTag/priceTemplate/mixin/store.utils";
import { mapGetters } from "vuex";
import empty from "../components/empty.vue";
import { deleteById } from "../mixin/store";
import { findItemBydIndex, getCollide, swapIndex } from "../mixin/store.utils";
import { collide } from "../mixin/utils";
export default {
  components: { empty },
  computed: {
    ...mapGetters(["templateList", "id"]),
    comTemplateList() {
      return this.templateList;
    },
  },
  data() {
    return {};
  },
  methods: {
    /* 碰撞检测 */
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
    /* 向上移动 */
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
    },
    /* 鼠标移入激活 */
    mouseenter(item) {
      item.isActive = true;
    },
    lock(item) {
      item.lock = !item.lock;
    },
    down(item) {
      var list = getCollide.call(this, item);
      swapIndex.call(this, item.z, Math.min(...list));
    },
    /* 鼠标点击锁定某个列表 */
    comfirm(item) {
      setId.call(this, item.id);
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
  $hh: 30px;
  background-color: #f8f8f8;
  border-radius: 5px;
  height: $hh;
  line-height: $hh;
}
li.active {
  background-color: var(--primary);
  color: white;
  i {
    color: white;
  }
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