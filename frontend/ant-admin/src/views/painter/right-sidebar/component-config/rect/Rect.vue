<template>
  <div class="rect" v-if="currentComponent">
    <a-card title="Rect config">
      <a-flex justify="space-between">
        <div>Background Color</div>
        <ColorPicker
          @change="addToHistory('Change text config')"
          v-model="currentComponent.backgroundColor"
        ></ColorPicker>
      </a-flex>
      <a-divider class="my-12"></a-divider>
      <a-flex justify="space-between">
        <div>Border color</div>
        <ColorPicker v-model="currentComponent.borderColor"></ColorPicker>
      </a-flex>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import ColorPicker from '@/views/components/color-picker/ColorPicker.vue';
import { currentComponent } from '@/views/painter/data/components';
import { addToHistory } from '@/views/painter/data/redo';
</script>

<style lang="scss" scoped></style>
