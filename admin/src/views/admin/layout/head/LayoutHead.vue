<template>
  <div class="flex justify-between items-center h-[100%] head">
    <div class="h-[100%]">

      <a-image :src="image" v-if="!!image" class="h-[100%]" />
      <span v-else>ESL</span>
    </div>
    <div>
      11
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  image: string
}>()
</script>

<style lang="scss" scoped>
.head {
  color: white;
}
</style>
