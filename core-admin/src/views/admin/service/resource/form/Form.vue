<template>
  <div class="form">
    <a-modal> </a-modal>
    <a-drawer
      v-model:visible="productDraw"
      title="Edit product"
      placement="right"
      :closable="false"
      :get-container="false"
      width="600px"
      :style="{ position: 'absolute' }"
      @close="productDraw = false"
    >
      <p>Some contents...</p>
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
import { productDraw } from "../data/form";
</script>

<style lang="scss" scoped></style>
