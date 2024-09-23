<template>
  <div v-if="visible" class="modal flex flex-s">
    <a-card class="inner" :body-style="{ height: '100%' }">
      <template #title>
        {{ data.name }}
      </template>
      <template #extra>
        <a-button @click="visible = false"> <IconClose /> </a-button>
      </template>
      <div class="flex list g-8">
        <div style="width: 120px">
          <ul class="overflow">
            <li v-for="item in data.items" :key="item.themeId">
              <img :src="item.imgSrc" alt="" />
              {{ item.themeName }}
            </li>
          </ul>
        </div>
        <div class="flex-1 flex flex-s content">
          <img :src="current?.imgSrc" style="width: 300px" />
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { LcdThemeResponse, ThemeItem } from "@/api/service/theme/theme";
import { ref } from "vue";

const visible = defineModel("visible");

const current = ref<ThemeItem>();
const props = defineProps<{
  data: LcdThemeResponse;
}>();
// eslint-disable-next-line prefer-destructuring
current.value = props.data.items[0];
</script>

<style lang="scss" scoped>
.modal {
  width: 100%;
  height: 100vh;
  background: #8f8f8f9f;
  z-index: 100;
  position: fixed;
  left: 0;
  top: 0;
  .inner {
    width: 60vw;
    min-width: 600px;
    height: 800px;
    img {
      width: 100%;
    }
    .list {
      overflow: auto;
      height: calc(100% - 40px);
    }
  }
  .content {
    background-color: #f8f8f8;
  }
}
</style>
