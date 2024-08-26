<template>
  <a-card title="素材分类" class="category" :body-style="{ padding: 0 }">
    <a-menu v-if="libraryCategoryOptions?.length > 0" :selectable="false">
      <a-menu-item v-for="(item, key) in libraryCategoryOptions" :key="key">
        {{ item.label }}
      </a-menu-item>
    </a-menu>
    <a-empty v-else />
  </a-card>
</template>

<script setup lang="ts">
import { libraryCategoryOptions } from "../data/options";
</script>

<style lang="scss" scoped>
.category {
  width: 300px;
}
</style>
