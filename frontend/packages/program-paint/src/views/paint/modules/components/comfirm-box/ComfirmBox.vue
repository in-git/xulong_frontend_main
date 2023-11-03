<template>
  <!-- 确定 -->
  <div
    v-if="show"
    class="confirm flex flex-s"
    @click.self="$emit('update:show', false)"
  >
    <div class="comfirm-wrap p-2">
      <div class="text-12 flex align-center">
        <x-icon name="info-circle" color="var(--warning)"></x-icon>
        <span class="text-999 text-12">{{ title }}</span>
      </div>
      <hr />
      <div class="text-12 text-999 px-16">
        {{ desc }}
      </div>
      <div class="flex flex justify-right mt-8">
        <div class="comfirm-button action-cancle mr-2" @click.stop="cancle">
          取消
        </div>
        <div class="action-comfirm comfirm-button" @click.stop="comfirm">
          确定
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  const props = defineProps({
    title: {
      type: String,
      default: '提示',
    },
    desc: String,
    comfirm: Function,
    show: Boolean,
  });
  const emits = defineEmits(['onConfirm', 'onCancel', 'update:show']);

  const comfirm = () => {
    if (props.comfirm) props.comfirm();
    emits('onConfirm');
    emits('update:show', false);
  };
  const cancle = () => {
    emits('onCancel');
    emits('update:show', false);
  };
</script>

<style lang="scss" scoped>
  .confirm {
    width: 100%;
    height: 100%;
    position: absolute;
    background-color: #11111167;
    top: 0;
    left: 0;
    .comfirm-wrap {
      background-color: white;
      width: 60%;
      border-radius: $radius-small;
    }

    .comfirm-button {
      padding: 4px 6px;
      cursor: pointer;
      border-radius: $radius-small;
      font-size: 12px;
    }
    .action-comfirm {
      color: $pink;
      border: 1px solid $pink;
      &:hover {
        background-color: $pink;
        color: white;
      }
    }
    .action-cancle {
      color: $primary;
    }
  }
</style>
