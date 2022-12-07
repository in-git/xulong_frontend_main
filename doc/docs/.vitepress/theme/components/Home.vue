<template>
  <h1>系统导航</h1>
  <div class="grid layout">
    <div
      class="item"
      v-for="n in navList"
      :style="{ backgroundColor: n.color }"
      :key="n"
    >
      <a :href="n.link" target="_blank"> {{ n.title }}</a>
    </div>
  </div>
  <ul>
    <li>旧服务器缓慢更新，功能稳定</li>
    <li>测试系统为当前正在联调的系统</li>
    <li>开发环境为代码未经过测试的系统</li>
  </ul>
</template>

<script setup lang="ts">
import { ref } from "vue";

const navList = ref([
  {
    title: "测试系统",
    color: "#fcbf49",
    link: "http://192.168.0.166:9999/epts",
  },
  {
    title: "【31】旧服务器",
    color: "#d00000",
    link: "http://192.168.0.31:9999/epts/",
  },
  {
    title: "开发环境",
    color: "#588157",
    link: "http://192.168.0.44:9999/epts/",
  },
]);
</script>

<style lang="scss" scoped>
.layout {
  display: grid;
  height: 100%;
  row-gap: 20px;
  column-gap: 20px;
  align-content: center;
  padding: 32px;
  grid-template-columns: 120px 120px 120px;
  .item {
    height: 120px;
    background-color: #468451;
    border-radius: 16px;
    display: flex;
    place-items: center;
    justify-content: center;
    cursor: pointer;
  }
  a {
    color: white;
    padding: 12px;
    text-decoration: none;
    display: inline-block;
    width: 80%;
    border-radius: 8px;
    display: flex;
    place-items: center;
    justify-content: center;
    height: 80%;
    border: 2px solid #fff;
    background-color: #e7e7e786;
  }
}
</style>
