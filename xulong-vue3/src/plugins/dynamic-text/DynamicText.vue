<template>
  <x-drag class="dynamic-text" title="动态字段"> </x-drag>
</template>

<script setup lang="ts">
import { listField } from "@/api/service/goods";
import { onMounted } from "vue";

onMounted(async () => {
  var fields =await listField();
  console.log(fields);

});
</script>

<style lang="scss" scoped>
.dynamic-text {
  width: 300px;
  height: 400px;
  background-color: white;
  left: 20%;
  top: 40%;
}
</style>
