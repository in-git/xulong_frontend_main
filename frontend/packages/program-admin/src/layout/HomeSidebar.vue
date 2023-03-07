<template>
  <div class="home-sidebar py-8 flex justify-between flex-col">
    <div class="sidebar-top flex flex-col align-center gr-4">
      <div class="text-16 text-bold px-4 text-center">旭龙物联</div>
      <div class="avatar"></div>
      <a-tag type="primary">总店</a-tag>
      <div class="text-999">Lorem ipsum dolor, siicing</div>
    </div>
    <a-divider></a-divider>
    <div class="flex-1 px-4">
      <ul class="nav-list gr-4 flex justify-center flex-col align-center">
        <li class="flex" :class="[{ 'nav-active': key == 0 }]" v-for="(item, key) in navList">
          <x-icon icon="house" class="mr-4"></x-icon>
          <div>首页</div>
        </li>
      </ul>
    </div>
    <div class="px-4">dibu</div>
  </div>
</template>

<script setup lang="ts">
const navList = ref(["1", "2", "3", "4"]);
</script>

<style lang="scss" scoped>
.home-sidebar {
  width: 320px;
  height: 100%;
  background-color: $dark;
  border-radius: $radius-lg;
  color: white;
  .avatar {
    width: 64px;
    height: 64px;
    background-color: #999;
    border-radius: 50%;
  }
  .nav-list {
    li {
      padding: 12px;
      border-radius: 12px;
      width: 200px;
      user-select: none;
      padding-left: 12px;
      cursor: pointer;
      &:hover {
        background-color:rgb(70, 70, 70);
      }
    }
  }
  .nav-active {
    background-color: #121212;
  }
}
</style>
