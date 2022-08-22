<template>
  <div class="__title__ text-muted text-nowrap">
    <slot></slot>
  </div>
</template>

<script>
export default {};
</script>

<style>
.__title__ {
  color: var(--title-color);
  font-size: 12px;
  white-space: nowrap;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>