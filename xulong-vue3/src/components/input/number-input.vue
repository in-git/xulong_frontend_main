<template>
  <div class="inline-block x-complex-input" :class="[{ disabled: disabled }]">
    <div class="inner px-2 justify-between">
      <label class="text-12" :for="id">{{ title }}</label>
      <input
        type="number"
        :id="id"
        @change="onInput"
        v-model.lazy="value"
        :disabled="disabled"
        @keydown.enter="onInput"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { nanoid } from "nanoid";
import { onMounted, ref } from "vue";
const emits = defineEmits(["update:value", "onChange"]);
const props = defineProps({
  value: Number,
  title: String,
  disabled: Boolean,
});
const id = nanoid();
const value = ref();

onMounted(() => {
  value.value = props.value;
});
/**
 * todo: 改变触发
 *
 * */
const onInput = () => {
  emits("onChange", value.value);
  emits("update:value", value.value);
};
</script>
<script lang="ts">
/**
 * todo:
 *
 * */
export default {
  name: "x-complex-input",
};
</script>

<style lang="scss" scoped>
.x-complex-input {
  width: 100px;
  .inner {
    border: 1px solid transparent;
    line-height: $form-height;
    border-radius: $radius-small;
    white-space: nowrap;
    &:hover {
      border: 1px solid #eee;
    }
  }
  label {
    display: inline-block;
    color: #aaa;
    width: 32px;
  }
  input {
    background: none;
    border: none;
    outline: none;
    width: $input-width;
    font-size: 12px;
    padding: 0;
    &:active {
      border: none;
      outline: none;
    }
  }
}

.disabled {
  cursor: not-allowed;
  color: #999;
  user-select: none;
  * {
    cursor: not-allowed;
    color: #999;
  }
}
</style>
