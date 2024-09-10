<template>
  <div class="h-[42px] flex justify-between items-center">
    <div class="text-[1.5rem] font-bold">编辑主题</div>
    <div>
      <div class="system__icon" @click="emit('close')">
        <CloseOutlined />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { CloseOutlined } from '@ant-design/icons-vue';
const emit = defineEmits(['close']);
</script>

<style lang="scss" scoped></style>
