<template>
  <div class="sidebar">
    <a-card>
      <template #cover>
        <a-image :src="image" v-if="!!image" class="h-[100%]" />
      </template>
      我的菜单
    </a-card>
    <a-menu mode="inline">
      <template v-for="item in userMenus" :key="item.id">

        <TreeItem :item="item" />

      </template>

    </a-menu>
  </div>
</template>

<script setup lang="ts">
import { userMenus } from '@/api/modules/user/utils'
import TreeItem from "./TreeItem.vue"

defineProps<{
  image: string
}>()
</script>

<style lang="scss" scoped></style>
