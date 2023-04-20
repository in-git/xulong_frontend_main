<template>
  <x-drag
    class="common-document"
    title="共享中心"
    v-if="commonDocument"
    @onClose="commonDocument = false"
  >
    <div class="px-16 flex gc-2 h-100 py-4">
      <div class="nav-list">
        <x-list-item active radius="2px" pointer v-for="item in navList">
          <div class="px-16">
            <x-icon :name="item.icon"></x-icon>
            <span class="text-12">{{ item.title }}</span>
          </div>
        </x-list-item>
      </div>
      <div class="nav flex-1">
        <component :is="currentComponent"></component>
      </div>
    </div>
  </x-drag>
</template>

<script setup lang="ts">
import { markRaw, ref } from "vue";
import ChatVue from "./service/ChatVue.vue";
import { commonDocument } from ".";

const navList = ref([
  {
    title: "消息留言",
    icon: "chat",
    component: markRaw(ChatVue),
  },
]);
const currentComponent = ref(navList.value[0].component);
</script>

<style lang="scss" scoped>
.common-document {
  width: 800px;
  height: 500px;
  left: 50%;
  top: 50%;
  transform: translate(-400px, -250px);
  .nav-list {
    width: 140px;
    border-right: 1px solid #eee;
    padding-right: 4px;
  }
}
</style>
