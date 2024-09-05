<template>
  <div class="flex justify-between items-center h-[100%] head px-4 py-2">
    <div class="h-[100%]">
      <a-image :src="image" v-if="!!image" class="h-[100%]" />
      <span v-else>ESL</span>
    </div>
    <div class="flex gap-2 items-center">
      <Lang />
      <a-divider type="vertical"></a-divider>
      <span> {{ userStore.$state.userInfo?.storeNo }}</span>
      <div class="system__icon">
        <UserOutlined />
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import Lang from "./lang/Lang.vue"
import useUserStore from '@/store/user'

const userStore = useUserStore()

defineProps<{
  image: string
}>()
</script>

<style lang="scss" scoped>
.head {
  border-bottom: 1px solid #9999;

}
</style>
