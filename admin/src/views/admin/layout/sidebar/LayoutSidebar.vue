<template>
  <div class="sidebar">
    <a-card>
      <template #cover>
        <XImage :height="120" :src="image" v-if="!!image" />
      </template>
      我的菜单
    </a-card>
    <a-menu selectable @select="onSelect" mode="inline">
      <template v-for="item in userMenus" :key="item.id">
        <TreeItem :item="item" />
      </template>
    </a-menu>
  </div>
</template>

<script setup lang="ts">
import { userMenus } from '@/api/modules/user/utils'
import TreeItem from "./TreeItem.vue"
import { createRouterTab, gotoRouter } from '@/router/utils'

defineProps<{
  image: string
}>()

const onSelect = (data: any) => {
  gotoRouter(data.key)

}
</script>

<style lang="scss" scoped></style>
