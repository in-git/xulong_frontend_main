<template>
  <div>
    <a-card title="选择模板">
      <div class="flex gc-4">
        <div class="flex-1">
          <a-table></a-table>
        </div>
        <div class="flex-1">
          <a-table> </a-table>
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listTemplate } from "@/api/service/template/template";
</script>

<style lang="scss" scoped></style>
