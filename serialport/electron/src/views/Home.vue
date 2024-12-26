<template>
  <div>
    <div class="banner h-[200px] bg-slate-800"></div>
    <div class="text-center">
      <h1 class="mt-4 text-[2rem] font-bold">桌面应用程序模版</h1>
      <div class="mt-4 text-[1.5rem]">欢迎访问</div>
    </div>
    <div class="flex justify-evenly gap-2 p-12">
      <div class="card bg-slate-100" v-for="item in 3" :key="item"></div>
    </div>
    <div v-for="item in 4" class="p-4">
      Lorem ipsum dolor sit amet consectetur adipisicing elit. Quidem quisquam
      nihil, sint ipsa autem temporibus corporis earum unde aperiam excepturi,
      hic ut ad. Quasi sapiente aut quo quod ex deleniti.
    </div>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
.card {
  flex: 1;
  height: 300px;
}
</style>
