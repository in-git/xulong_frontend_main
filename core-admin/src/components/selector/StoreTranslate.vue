<template>
  <div class="flex gap-2 items-center">
    <a-card :title="t['源门店']" class="h-full">
      <StoreSelector mode="list" v-model="from" :multiple="false"></StoreSelector>
    </a-card>
    <IconDoubleRight />
    <a-card :title="t['目标门店']" class="h-full">
      <StoreSelector mode="list" v-model="to" :multiple="false"></StoreSelector>
    </a-card>
  </div>
</template>

<script setup lang="ts">
const from = defineModel<string[]>("from");
const to = defineModel<string[]>("to");

const t = translate("商品信息");
</script>

<style lang="scss" scoped></style>
