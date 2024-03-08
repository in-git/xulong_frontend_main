<template>
  <div class="group">
    <!--  -->
    <!--  -->
    <a-card
      title="Group config"
      v-if="groupComputed.length > 0"
      :bodyStyle="{
        maxHeight: '400px',
        overflowY: 'auto',
      }"
    >
      <a-flex justify="space-between">
        <div>Items</div>
        <a-tag>
          {{ groupConfig.selectedComponents.length }}
        </a-tag>
      </a-flex>
      <a-divider class="my-12"></a-divider>
      <a-flex justify="space-between">
        <div>Group position</div>
        <GridVue :options="options" @change="v => v()"></GridVue>
      </a-flex>
      <a-divider class="my-12"></a-divider>
      <div>
        <a-button type="primary" danger block @click="deleteGroup">Delete</a-button>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import GridVue from '@/components/grid/Grid.vue';
import { deleteGroup, groupConfig } from '@/views/painter/body/group/data';
import { options } from './data';

const groupComputed = computed(() => {
  return groupConfig.value.selectedComponents;
});
</script>

<style lang="scss" scoped>
.group-item {
  .action {
    opacity: 0;
  }
  &:hover {
    .action {
      opacity: 1;
    }
  }
}
</style>
