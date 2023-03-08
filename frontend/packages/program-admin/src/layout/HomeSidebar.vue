<template>
  <div class="home-sidebar py-8 flex justify-between flex-col">
    <div class="sidebar-top flex flex-col align-center gr-4">
      <div class="text-16 text-bold px-4 text-center">公司名字</div>
      <div class="avatar"></div>
      <a-tag type="primary">总店</a-tag>
      <div class="text-999">Lorem ipsum dolor, siicing</div>
    </div>
    <a-divider></a-divider>
    <div class="flex-1 px-4">
      <ul class="nav-list gr-4 flex justify-center flex-col align-center">
        <li
          class="flex px-4 py-2"
          :class="[{ 'nav-active': key == 0 }]"
          v-for="(item, key) in navList"
        >
          <x-icon icon="house" class="mr-4"></x-icon>
          <div>{{ item.title }}</div>
        </li>
      </ul>
    </div>
    <div class="px-4 paint-info p-4 flex flex-col">
      <h3 class="text-white">模板绘制</h3>
      <div class="flex-1 text-999">Lorem ipsum dolor sit amet, consectetur</div>
      <a-button type="primary" block>立即前往</a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
const navList = ref([
  {
    title: "首页"
  },
  {
    title: "价钱列表"
  },
  {
    title: "钱包"
  },
  {
    title: "反馈"
  },
  {
    title: "粉丝管理"
  }
]);
</script>

<style lang="scss" scoped>
.home-sidebar {
  .paint-info {
    background-color: #e2e2e2b9;
    width: 80%;
    height: 200px;
    margin: auto;
    background-color: #414141;
    border-radius: $radius-lg;
  }
  width: 260px;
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
      border-radius: $radius-lg;
      width: 200px;
      user-select: none;
      padding-left: 12px;
      cursor: pointer;
      &:hover {
        background-color: rgb(70, 70, 70);
      }
    }
  }
  .nav-active {
    background-color: #121212;
  }
}
</style>
