<template>
  <div class="px-16 flex gr-8 w-100 gc-4">
    <div class="flex-1">
      <SelectGoods />
      <!-- <TemplateVue></TemplateVue> -->
    </div>
    <BaseConfig class="flex-1 h-100"></BaseConfig>

  </div>
</template>

<script setup lang="ts">
import BaseConfig from "./mission/Mission.vue";
import TemplateVue from "./template/Template.vue"
import SelectGoods from "./mission/SelectGoods.vue";
</script>

<style lang="scss" scoped>
.title {
  width: fit-content;
}
.week {
  display: flex;
  gap: 8px;
  div {
    width: fit-content;
    padding: 8px 12px;
    background-color: red;
    color: white;
  }
}
.change-title {
  background-color: red;
  color: white;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 40px;
}
</style>
