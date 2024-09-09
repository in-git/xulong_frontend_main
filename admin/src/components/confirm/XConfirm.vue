<template>
  <a-popconfirm v-bind="$attrs" title="是否执行" placement="bottom">
    <slot></slot>
  </a-popconfirm>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped></style>
