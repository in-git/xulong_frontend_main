<template>
  <div class="flex flex-s w-100 h-100 not-found">
    <a-button @click="gotoHome">
      <icon-home></icon-home>
    </a-button>
  </div>
</template>

<script setup lang="ts">
  import { useRouter } from 'vue-router';

  const router = useRouter();
  const gotoHome = () => {
    router.push('/home');
  };
</script>

<style lang="scss" scoped>
  .not-found {
    height: 100vh;
  }
</style>
