<template>
  <div class="flex gap-2 items-center">
    <a-card title="源门店">
      <StoreSelector v-model="from" :multiple="false"></StoreSelector>
    </a-card>
    <IconDoubleRight />
    <a-card title="目标门店">
      <StoreSelector v-model="to" :multiple="false"></StoreSelector>
    </a-card>
  </div>
</template>

<script setup lang="ts">
const from = defineModel<string[]>("from");
const to = defineModel<string[]>("to");
</script>

<style lang="scss" scoped></style>
