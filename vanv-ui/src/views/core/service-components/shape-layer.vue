<template>
  <div>
    <ul v-if="templateList.length > 0">
      <li
        class="px-4 py-3 mb-2 flex justify-between align-center"
        v-for="(item,key) in templateList"
        :key="key"
      >
        <div>{{ item.desc }} {{ item.z }}</div>
        <div>
          <el-button type="text" size="mini">
            <i class="el-icon-sort-down"></i
          ></el-button>
          <el-button
            type="text"
            size="mini"
            @click="up(item)"
            :disabled="templateList.length === item.z"
          >
            <i class="el-icon-sort-up"></i
          ></el-button>
        </div>
      </li>
    </ul>
    <empty v-else />
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import empty from "../components/empty.vue";
import { collide } from "../mixin/utils";

export default {
  components: { empty },
  computed: {
    ...mapGetters(["templateList"]),
  },
  data() {
    return {};
  },
  methods: {
    up(item) {
      let arr = [],
        temp;
      this.templateList.forEach((node) => {
        if (node === item) {
          return;
        } else {
          var isCollide = collide(node, item);
          if (isCollide) {
            arr.push(node);
          }
        }
      });
      arr = arr.sort((a, b) => {
        return b.z - a.z;
      });
      var target = arr.find((obj) => {
        if (obj.z > item.z) {
          return obj;
        }
      });
      if (!target) return;
      temp = target.z;
      target.z = item.z;
      item.z = temp;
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