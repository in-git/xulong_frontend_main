<template>
  <div>
    <div class="system__icon" v-if="modalValue" @click="toggle">
      <component :is="visibleIcon"></component>
    </div>
    <div class="system__icon" v-else @click="toggle">
      <component :is="hiddenIcon"></component>
    </div>
  </div>
</template>

<script setup lang="ts">
const modalValue = defineModel<boolean>('modalValue');
const toggle = () => {
  modalValue.value = !modalValue.value;
};
defineProps<{
  visibleIcon: any;
  hiddenIcon: any;
}>();
</script>

<style lang="scss" scoped></style>
