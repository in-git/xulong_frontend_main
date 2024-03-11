<template>
  <div class="form-save">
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
    mode: string;
  }>(),
  {},
);
</script>

<style lang="scss" scoped></style>
