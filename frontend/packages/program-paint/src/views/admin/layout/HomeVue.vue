<template>
  <a-layout class="main-layout">
    <a-layout-sider :collapsible="false">
      <SidebarVue />
      <!-- trigger -->
      <template #trigger="{ collapsed }">
        <IconCaretRight v-if="collapsed"></IconCaretRight>
        <IconCaretLeft v-else></IconCaretLeft>
      </template>
    </a-layout-sider>
    <a-layout class="mx-4">
      <a-layout-header class="px-20 border-bottom layout-header">
        <div class="flex justify-between">
          <div>
            {{ currentNavigation.meta.title }}
          </div>
          <!-- 右侧 -->
          <div class="flex gc-8 align-center">
            <a-dropdown :popup-max-height="false" position="bottom">
              <a-button size="mini">
                多语言
                <icon-caret-down />
              </a-button>
              <template #content>
                <a-doption>中文</a-doption>
              </template>
            </a-dropdown>
            <a-dropdown :popup-max-height="false" position="br">
              <a-avatar class="cursor-pointer" :size="32">
                <IconUser />
              </a-avatar>
              <template #content>
                <a-doption>退出系统</a-doption>
                <a-doption>设置</a-doption>
              </template>
            </a-dropdown>
          </div>
        </div>
      </a-layout-header>
      <a-layout>
        <a-layout-content>
          <component :is="realComponent"></component>
        </a-layout-content>
        <!-- <a-layout-footer>Footer</a-layout-footer> -->
      </a-layout>
    </a-layout>
  </a-layout>
</template>
<script lang="ts" setup>
import { IconCaretRight, IconCaretLeft } from "@arco-design/web-vue/es/icon";
import SidebarVue from "./SidebarVue.vue";
import { currentNavigation } from "@/data/bus/system";
import { defineAsyncComponent, markRaw, ref } from "vue";
import { watch } from "vue";

type Module = { [key: string]: any };

const realComponent = ref();
/* 批量导入组件 */
const localComponents: Record<string, Module> = import.meta.glob(
  "../service/**/*.vue"
);

let components: any = {};
Object.keys(localComponents).forEach((key) => {
  //匹配.vue结尾的文件名
  const match: RegExpMatchArray | null = key.match(/[\w]+(?=.vue)/);
  if (!match) return;
  //组件名
  const name: string = match[0];
  //组件实例
  const path: any = localComponents[key];
  const component: Module = defineAsyncComponent(path);

  //全局注册

  components[name] = component;
});

watch(currentNavigation, () => {
  const currentComponent = currentNavigation.value.component;
  const paths = currentComponent.split("/");
  if (paths.length > 0) {
    const componentName: any = paths[1];
    console.log(components);

    realComponent.value = markRaw(components[componentName]);
  }
});
</script>
<style scoped lang="scss">
.main-layout {
  height: 100vh;
  background: var(--color-fill-2);
  border: 1px solid var(--color-border);
  .layout-header {
    background-color: #343434 !important;
    color: white;
  }
}
.main-layout :deep(.arco-layout-sider) .logo {
  height: 32px;
  margin: 12px 8px;
  background: rgba(255, 255, 255, 0.2);
}
.main-layout :deep(.arco-layout-header) {
  height: 64px;
  line-height: 64px;
  background: var(--color-bg-3);
}
.main-layout :deep(.arco-layout-footer) {
  height: 48px;
  font-weight: 400;
  font-size: 14px;
  line-height: 48px;
}
.main-layout :deep(.arco-layout-content) {
  font-weight: 400;
  font-size: 14px;
  background: var(--color-bg-3);
}
</style>
