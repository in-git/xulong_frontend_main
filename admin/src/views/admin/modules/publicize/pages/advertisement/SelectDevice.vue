<template>
  <div>
    <a-tabs>
      <a-tab-pane key="device" tab="选择设备">
        <a-card>
          <MediaTable v-model:selected-keys="form.objects"></MediaTable>
        </a-card>
      </a-tab-pane>
      <a-tab-pane key="group" tab="选择分组"></a-tab-pane>
      <a-tab-pane key="all" tab="选择全部"></a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import { form } from '../../data/form';
</script>

<style lang="scss" scoped></style>
