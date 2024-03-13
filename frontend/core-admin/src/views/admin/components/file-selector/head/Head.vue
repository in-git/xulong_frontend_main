<template>
  <div class="flex align-center core-head">
    <div>文件选择</div>
    <div class="icon flex flex-s" @click="emit('update:visible', false)">
      <IconClose />
    </div>
  </div>
</template>

<script setup lang="ts">
const emit = defineEmits(["update:visible"]);
</script>

<style lang="scss" scoped>
.core-head {
  line-height: 42px;
  justify-content: space-between;
  padding: 0 12px;
  border-bottom: 1px solid #ddeede;
  .icon {
    width: 28px;
    cursor: pointer;
    height: 28px;
  }
}
</style>
