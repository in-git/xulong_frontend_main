<template>
  <div class="overflow-auto distribution flex gap-4 h-[100%]">
    <div class="w-[300px] h-[100%]" style="min-width: 300px">
      <MediaSelector />
    </div>
    <ThemeCanvas />
    <Config style="min-width: 300px"></Config>
  </div>
</template>

<script setup lang="ts">
import ThemeCanvas from './canvas/ThemeCanvas.vue';
import Config from './config/Config.vue';

const route = useRoute();

onMounted(() => {
  const { mediaId } = route.query;
});
</script>

<style lang="scss" scoped>
.distribution {
  height: calc(100vh - 156px);
}
</style>
