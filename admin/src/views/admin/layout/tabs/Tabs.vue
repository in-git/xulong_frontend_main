<template>
  <a-card :body-style="{ padding: '1rem', paddingTop: '0' }" class="my-4">
    <a-breadcrumb class="mt-4">
      <a-breadcrumb-item>Home</a-breadcrumb-item>
    </a-breadcrumb>
    <a-divider></a-divider>
    <a-tabs @tab-click="onSelect" v-model:active-key="currentTab" type="editable-card" hideAdd @edit="onEdit">
      <a-tab-pane :tab="item.meta.title" v-for="item in computedTab" :key="item.path">
        <slot></slot>
      </a-tab-pane>
    </a-tabs>
  </a-card>
</template>

<script setup lang="ts">
import type { UserRouter } from '@/api/modules/user/user'
import { findUserRouterByPath, userMenus } from '@/api/modules/user/utils'
import { gotoRouter } from '@/router/utils'
import usePageStore from '@/store/pages'

const currentTab = ref('home')

const pageStore = usePageStore()


const onEdit = (path: any) => {
  let tabs = pageStore.$state.tabs
  pageStore.$state.tabs = tabs.filter((item: UserRouter) => item.path !== path)
  const last = pageStore.$state.tabs[tabs.length - 1]
  currentTab.value = last.path
  gotoRouter(currentTab.value)
  console.log(pageStore.$state.tabs)
}

const onSelect = (path: any) => {
  gotoRouter(path)
}


const computedTab = computed(() => {
  if (pageStore.$state.tabs.length === 0) {
    let target = findUserRouterByPath(userMenus.value, 'home')
    if (target) {
      return [target]
    }
    return []
  }
  return pageStore.$state.tabs
})

</script>

<style lang="scss" scoped>
:deep(.ant-tabs-tab) {
  padding: 4px 1rem !important;
  border-radius: 4px !important;
}
</style>
