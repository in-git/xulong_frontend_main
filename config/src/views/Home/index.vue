<template>
  <div class="Home flex justify-center items-center flex-col">
    <h1>旭龙配置工具首页</h1>
    <div class="flex">
      <h3>
        <a target="_blank" @click="gotoPath(item)" v-for="item in routerList">{{ item.name }}</a>
      </h3>
    </div>
  </div>
</template>

<script setup lang="ts">
import router from '@/router';

interface IRouter {
  name: string;
  path: string;
}
const routerList: IRouter[] = [
  {
    name: '货价工具',
    path: '/acquisitionTool',
  },
  {
    name: '基站工具',
    path: '/station',
  },
];

const gotoPath = (item: IRouter) => {
  router.push(item.path);
};
</script>

<style lang="scss" scoped>
.Home {
  height: 100vh;
  background-color: black;
  color: white;
  h1 {
    font-size: 64px;
  }
  h3 {
    font-size: 32px;
  }
}
</style>
