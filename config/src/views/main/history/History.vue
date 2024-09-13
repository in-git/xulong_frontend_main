<template>
  <div class="history">
    <a-card title="历史记录">
      <a-list :data-source="historyList">
        <template #renderItem="{ item }">
          <a-list-item-meta :title="item.clientTypeName"></a-list-item-meta>
        </template>
      </a-list>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { historyList } from '..';
</script>

<style lang="scss" scoped></style>
