<template>
  <div class="form-save mx-24" :class="[position]">
    <a-button type="primary" size="middle" htmlType="submit" v-bind="$attrs">
      <template #icon>
        <SaveOutlined />
      </template>
      <span v-if="!mode">Save</span>
      <span v-else>Update</span>
    </a-button>
  </div>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    mode: boolean;
    position?: 'left' | 'right' | 'center';
  }>(),
  {
    position: 'center',
  },
);
</script>

<style lang="scss" scoped></style>
