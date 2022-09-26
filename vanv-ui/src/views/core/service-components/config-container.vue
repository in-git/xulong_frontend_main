<template>
  <div>
    <div v-if="!!id">
      <!-- 核心组件 -->
      <component :is="component"></component>
      <position class="mt-4"></position>
    </div>
    <!-- 没有组件的状态 -->
    <div v-else>
      <!-- <img src="../image/empty.svg" class="w-60" alt="" />
      <div class="text-gray text-bold mt-4">没有选择图形</div> -->
      <empty></empty>
    </div>
  </div>
</template>

<script>
import path from "path";
import { mapGetters } from "vuex";
import Empty from "../components/empty.vue";
import { getById } from "../mixin/store.utils";
import Position from "./position.vue";
const files = require.context("./shapes", true, /\.vue$/);
const pages = {};
const names = [];
// 组件导入
files.keys().forEach((key) => {
  const name = path.basename(key, ".vue");
  names.push(name);
  /**
   * path.basename获取vue文件名，也可以用正则表达式匹配
   * key.replace(/^\.\/(.*)\.\w+$/, '$1')
   **/
  pages[name] = files(key).default || files(key);
});

export default {
  components: {
    ...pages,
    Empty,
    Position,
  },
  data() {
    return {
      component: null,
    };
  },
  mounted() {},
  computed: {
    ...mapGetters(["active", "id", "templateList"]),
  },
  watch: {
    id(id) {
      if (!id) return;
      var shape = getById.call(this, id);
      for (const key in pages) {
        var index = key.split("shape-").includes(shape.class);
         console.log(index, key.split("shape-"),shape.class);
        if (index > 0) {
         
          this.component = pages[key];
        }
      }
    },
  },
};
</script>

<style>
</style>