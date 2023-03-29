<template>
  <a-popconfirm content="确定删除吗" position="br" @ok="ok" @cancel="cancel">
    <a-button :disabled="disabled" status="danger"><slot>批量删除</slot></a-button>
  </a-popconfirm>
</template>

<script setup lang="ts">
const emit = defineEmits(["ok", "cancel"]);
var props = defineProps({
    disabled:Boolean
});
function ok() {
  emit("ok");
}
function cancel() {
  emit("cancel");
}
</script>

<style lang="scss" scoped></style>
