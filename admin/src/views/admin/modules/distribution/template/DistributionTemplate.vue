<template>
  <div class="template">
    <TemplateSelector v-model="distributionConfig.templateId" :query="query"></TemplateSelector>
  </div>
</template>

<script setup lang="ts">
import { type ITemplate } from '@/api/modules/esl/template';
import { useQuery, useTable } from '@/hooks/table';
import { distributionConfig } from '../data/data';
const query = useQuery<ITemplate>({
  templateName: '',
});
</script>

<style lang="scss" scoped>
:deep(.ant-card) {
  box-shadow: none;
  border-radius: 0;
  overflow: hidden;
}
.template {
  width: 360px;
  height: 100%;
  overflow-y: auto;
  li {
    border: 1px solid transparent;
    border-radius: var(--radius);
    overflow: hidden;
  }

  :deep(.ant-card-body) {
    border-top: 1px solid var(--border-color);
  }
}
.active {
  background: var(--primary);
  border: 1px solid var(--primary);
}
</style>
