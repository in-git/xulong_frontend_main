<template>
  <div class="form">
    <a-drawer
      title="Basic Drawer"
      placement="right"
      :closable="false"
      :open="open"
      :get-container="false"
      :style="{ position: 'absolute' }"
      @close="open = false"
    >
      <p>Some contents...</p>
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
import { open } from "./data";
</script>

<style lang="scss" scoped></style>
