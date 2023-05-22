<template>
  <a-popconfirm
    :content="tc['是否执行']"
    position="br"
    @ok="ok"
    @cancel="cancel"
    :ok-text="tc['确定']"
    :cancel-text="tc['取消']"
    v-bind="$attrs"
  >
    <a-button size="small" :disabled="disabled" status="danger" v-bind="$attrs">
      <slot> {{ tc["批量删除"] }}</slot>
    </a-button>
  </a-popconfirm>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";

const emit = defineEmits(["ok", "cancel"]);
const tc = translate("公共模块");
var props = defineProps({
  disabled: Boolean,
});
function ok() {
  emit("ok");
}
function cancel() {
  emit("cancel");
}
</script>

<style lang="scss" scoped></style>
