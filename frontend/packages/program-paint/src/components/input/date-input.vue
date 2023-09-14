<template>
  <div class="x-date flex justify-between">
    <div class="text-999 text-nowrap text-12">选择日期</div>
    <input type="date" @change="onInput" v-model.lazy="newVal" />
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from "vue";
const emits = defineEmits(["update:value", "onChange"]);
const props = defineProps({
  value: String,
});

const onInput = () => {
  emits("onChange", newVal.value);
  emits("update:value", newVal.value);
};

var newVal = ref();
watch(
  props,
  () => {
    newVal.value = props.value;
  },
  { immediate: true }
);
</script>
<script lang="ts">
export default {
  name: "x-date-input",
};
</script>

<style lang="scss" scoped>
.x-date {
  width: 100%;
  border: 1px solid transparent;
  input {
    width: 100px;
    border: 1px solid transparent;
    &:hover {
      border: 1px solid #eee;
    }
  }
}
</style>
