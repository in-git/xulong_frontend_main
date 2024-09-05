<template>
  <a-layout class="flex gap-4">
    <a-layout-sider theme="light">
      <LayoutSidebar :image="logoSrc" />
    </a-layout-sider>
    <a-layout>
      <LayoutHead></LayoutHead>

      <a-layout>

        <a-layout-content>
          <Tabs>

            <a-card>
              <RouterView />
            </a-card>
          </Tabs>


        </a-layout-content>
      </a-layout>
    </a-layout>
  </a-layout>
</template>
<script lang="ts" setup>
import LayoutHead from "../head/LayoutHead.vue"
import { getAccountInfo, getProfile } from '@/api/modules/user/utils'
import LayoutSidebar from '../sidebar/LayoutSidebar.vue'
import Tabs from "../tabs/Tabs.vue"
const logoSrc = ref<string>('')
getProfile()

onMounted(async () => {
  const { logo } = await getAccountInfo()
  logoSrc.value = logo
})

</script>
<style lang="scss" scoped>
:deep(.ant-layout) {
  height: calc(100vh) !important;

}
</style>
