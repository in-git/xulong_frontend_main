<template>
  <div>
    <div class="banner h-[200px] bg-slate-800" :style="{ background }"></div>
    <div class="text-center">
      <h1 class="mt-4 text-[2rem] font-bold">桌面应用程序模版</h1>
      <div class="mt-4 text-[1.5rem]">欢迎访问</div>
    </div>
    <div class="flex justify-evenly gap-2 p-8">
      <div class="card bg-slate-100">
        <HTML2Canvas />
      </div>
      <div class="card bg-slate-200"></div>
      <div class="card bg-slate-300"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
const background = ref(`rgb(30 41 59 / var(--tw-bg-opacity, 1))`);
</script>

<style lang="scss" scoped>
.card {
  flex: 1;
  height: 300px;
  padding: 1rem;
}
</style>
