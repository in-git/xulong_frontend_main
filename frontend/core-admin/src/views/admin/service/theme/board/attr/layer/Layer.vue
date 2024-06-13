<template>
  <div class="mt-12">
    <a-card title="图层列表" :body-style="{ padding: 0 }">
      <ul ref="ulRef">
        <li v-for="item in componentList" :key="item.z">
          <span>
            {{ item.name }}
          </span>
        </li>
      </ul>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { useSortable } from "@vueuse/integrations/useSortable";
import { nextTick, onMounted, ref } from "vue";
import { componentList } from "../../data/data";

const ulRef = ref();

onMounted(() => {
  nextTick(() => {
    if (componentList.value) {
      useSortable(ulRef, componentList.value, {
        animation: 200
      });
    }
  });
});
</script>

<style lang="scss" scoped>
li {
  line-height: 24px;
  cursor: pointer;
  padding: 8px 12px;
  &:hover {
    background: #f8f8f8;
  }
}
</style>
