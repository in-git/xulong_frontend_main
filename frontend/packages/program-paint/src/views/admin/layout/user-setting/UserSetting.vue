<template>
  <div
    class="user-setting p-16 h-100 flex flex-col gr-6"
    v-if="showUserModal"
    v-draggable="true"
  >
    <div class="flex justify-between" data-drag>
      <div class="x-tabs flex">
        <div
          class="tab-item"
          :class="{ active: current.index === item.index }"
          v-for="item in tabs"
          :key="item.index"
          @click="selectTab(item)"
        >
          {{ item.text }}
        </div>
      </div>

      <div class="close-button px-12" @click="showUserModal = false">关闭</div>
    </div>
    <div class="flex-1">
      <component :is="current.component"></component>
    </div>
  </div>
</template>

<script setup lang="ts">
import { markRaw, ref } from "vue";
import { showUserModal } from "../bus";
import BaseSetting from "./BaseSetting.vue";
import PageSetting from "./PageSetting.vue";
import Password from "./Password.vue";

type Tab = {
  text: string;
  index: number;
  component: any;
};
const current = ref<Tab>({
  index: 0,
  component: markRaw(BaseSetting),
  text: "基础信息",
});

const tabs = [
  {
    text: "基础信息",
    index: 0,
    component: markRaw(BaseSetting),
  },
  {
    text: "密码配置",
    index: 1,
    component: markRaw(Password),
  },
  {
    text: "网页设置",
    index: 3,
    component: markRaw(PageSetting),
  },
];

/**
 * todo:
 *
 * */
const selectTab = (item: Tab) => {
  current.value = item;
};
</script>

<style lang="scss" scoped>
$hh: 32px;
.user-setting {
  width: 700px;
  position: fixed;
  height: 500px;
  left: calc(50% - 350px);
  top: calc(50% - 250px);
  background-color: white;
  box-shadow: 0 0 25px #808080b4;
  border-radius: 8px;
  z-index: 1000;
}
.x-tabs {
  line-height: $hh;
  height: $hh;
  .tab-item {
    padding: 0 12px;
    cursor: pointer;
    border-radius: 4px;
  }
  .active {
    color: $primary;
    font-weight: bold;
  }
}
.close-button {
  line-height: $hh;
  height: $hh;
  color: #f34e85;
  border-radius: 4px;
  cursor: pointer;
}
</style>
