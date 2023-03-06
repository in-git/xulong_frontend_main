<template>
  <!-- 确定 -->
  <div class="confirm flex flex-s" v-if="show">
    <div class="comfirm-wrap p-2">
      <div class="text-12">
        <x-icon name="info-circle" color="var(--warning)"></x-icon>
        <span class="text-999 text-12">{{ title }}</span>
      </div>
      <hr />
      <div class="flex flex justify-right mt-4">
        <div class="comfirm-button action-cancle" @click="cancle">取消</div>
        <div class="action-comfirm comfirm-button" @click="comfirm">确定</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
const props = defineProps({
  title: String,
  comfirm: Function,
  show: Boolean,
});

const emits = defineEmits(["onConfirm", "onCancel", "update:show"]);

const comfirm = () => {
  console.log(props.comfirm);

  if (props.comfirm) props.comfirm();
  emits("onConfirm");
  emits("update:show", false);
};
const cancle = () => {
  emits("onCancel");
  emits("update:show", false);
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
    background-color: $pink;
    color: white;
  }
  .action-cancle {
    color: $primary;
  }
}
</style>
