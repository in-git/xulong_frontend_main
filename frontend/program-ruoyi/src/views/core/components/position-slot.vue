<template>
  <div class="flex position-config px-4">
    <div class="flex-2 flex">
      <slot></slot>
    </div>
    <div class="flex-1 text-nowrap text-center overflow-hidden">
      <slot name="plugin"></slot>
    </div>
  </div>
</template>

<script>
export default {};
</script>

<style lang="scss" scoped>
.position-config {
  height: 40px;
  line-height: 40px;
  column-gap: 10px;
}
</style>