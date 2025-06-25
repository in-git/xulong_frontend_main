<template>
  <div>
    {{ t('Hi') }}
  </div>
</template>

<script setup lang="ts">
const { t, locale } = useI18n();
</script>

<style lang="scss" scoped></style>
