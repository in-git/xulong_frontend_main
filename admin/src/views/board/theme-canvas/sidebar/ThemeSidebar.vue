<template>
  <div class="canvas-sidebar h-[100%] overflow-y-auto">
    <TemplateSelector :query="query"></TemplateSelector>
  </div>
</template>

<script setup lang="ts">
import type { ITemplate } from '@/api/modules/esl/template';
import { useQuery } from '@/hooks/table';

const query = useQuery<ITemplate>();
const templateData = ref();
</script>

<style lang="scss" scoped></style>
