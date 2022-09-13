<template>
  <div>
    <ul v-if="templateList.length > 0">
      <li
        class="px-4 py-3 mb-2 flex justify-between align-center"
        v-for="item in templateList"
        :key="item.z"
      >
        <div>{{ item.desc }} {{ item.z }}</div>
        <div>
          <el-button type="text" size="mini" @click="down(item)">
            <i class="el-icon-sort-down"></i
          ></el-button>
          <el-button type="text" size="mini">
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
import { getById, setById, setTemplateList } from "../mixin/store";

/* 矩形相交检测 */
var collide = function (rect1, rect2) {
  var maxX, maxY, minX, minY;
  maxX =
    rect1.x + rect1.w >= rect2.x + rect2.w
      ? rect1.x + rect1.w
      : rect2.x + rect2.w;
  maxY =
    rect1.y + rect1.h >= rect2.y + rect2.h
      ? rect1.y + rect1.h
      : rect2.y + rect2.h;
  minX = rect1.x <= rect2.x ? rect1.x : rect2.x;
  minY = rect1.y <= rect2.y ? rect1.y : rect2.y;

  if (maxX - minX <= rect1.w + rect2.w && maxY - minY <= rect1.h + rect2.h) {
    return true;
  } else {
    return false;
  }
};
export default {
  components: { empty },
  computed: {
    ...mapGetters(["templateList"]),
  },
  data() {
    return {
      sId: null,
      sz: -1,
    };
  },
  methods: {
    down(item) {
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
        console.log(obj.z);
        if (obj.z < item.z) {
          return obj;
        }
      });
      temp = target.z;
      target.z = item.z;
      item.z = temp;
      // setTemplateList.call(
      //   this,
      //   this.templateList.sort((a, b) => {
      //     return b.z - a.z;
      //   })
      // );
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