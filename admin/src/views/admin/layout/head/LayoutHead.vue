<template>
  <div class="pt-4">
    <a-card :bordered="false" :body-style="{ padding: 0 }">
      <div class="h-[100%] head px-4 py-2">
        <div class="flex gap-2 items-center justify-between w-[100%] text-[12px]">
          <div class="flex items-center user-info " v-if="info">
            账号信息：
            <span class="text-gray-400">门店编码：</span>
            <span> {{ info.storeNo }}</span>
            <a-divider type="vertical"></a-divider>
            <span class="text-gray-400">
              <GlobalOutlined /> 语言：
            </span>
            {{ info.lang }}
            <a-divider type="vertical"></a-divider>
            <span class="text-gray-400">
              平台：{{ info.platform }}
            </span>
          </div>
          <div class="flex gap-2 items-center">
            <Lang />
            <a-divider type="vertical"></a-divider>
            <div class="system__icon">
              <UserOutlined />
            </div>
          </div>
        </div>
      </div>
    </a-card>

  </div>
</template>

<script setup lang="ts">
import { GifOutlined, GiftFilled } from "@ant-design/icons-vue"
import Lang from "./lang/Lang.vue"
import useUserStore from '@/store/user'

const userStore = useUserStore()


const info = computed(() => userStore.$state.userInfo)
</script>

<style lang="scss" scoped>
.user-info {
  line-height: 24px;
  height: 24px;
}
</style>
