<template>
  <a-popconfirm
    :content="tc['是否执行']"
    position="br"
    :ok-text="tc['确定']"
    :cancel-text="tc['取消']"
    v-bind="$attrs"
    @ok="ok"
    @cancel="cancel"
  >
    <a-button :disabled="disabled" status="danger" type="text" v-bind="$attrs">
      <slot>
        <icon-delete size="14" />
        {{ tc['批量删除'] }}
      </slot>
    </a-button>
  </a-popconfirm>
</template>

<script setup lang="ts">
  import translate from '@/hook/useTranslate';

  const emit = defineEmits(['ok', 'cancel']);
  const tc = translate('公共模块');
  defineProps({
    disabled: Boolean,
  });
  function ok() {
    emit('ok');
  }
  function cancel() {
    emit('cancel');
  }
</script>

<style lang="scss" scoped></style>
