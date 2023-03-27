<template>
  <div class="inline-block x-number-input" :class="[{ disabled: disabled }]">
    <div class="inner px-16 justify-between">
      <label class="text-12" :for="id">{{ title }}</label>
      <input
        type="number"
        :id="id"
        @change="onInput"
        v-model.lazy="newVal"
        :disabled="disabled"
        @keydown.enter="onInput"
        :min="min"
        :max="max"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { nanoid } from "nanoid";
import { ref, watch } from "vue";
const emits = defineEmits(["update:value", "onChange"]);
const props = defineProps({
  value: [Number,String],
  title: String,
  disabled: Boolean,
  min: {
    type: [Number,String],
    default: 0,
  },
  max: {
    type:  [Number,String],
    default: 1200,
  },
});
const id = nanoid();
var newVal = ref();
watch(
  props,
  () => {
    newVal.value = props.value;
  },
  { immediate: true }
);
/**
 * todo: 改变触发
 *
 * */
const onInput = () => {
  emits("onChange", newVal.value);
  emits("update:value", newVal.value);
};
</script>
<script lang="ts">
/**
 * todo:
 *
 * */
export default {
  name: "x-number-input",
};
</script>

<style lang="scss" scoped>
.x-number-input {
  vertical-align:middle;
  .inner {
    border: 1px solid transparent;
    line-height: $item-height;
    border-radius: $radius-small;
    white-space: nowrap;
    &:hover {
      border: 1px solid #eee;
    }
  }
  label {
    display: inline-block;
    color: #aaa;
    min-width: 16px;
  }
  input {
    background: none;
    border: none;
    outline: none;
    width: $input-width;
    font-size: 12px;
    padding: 0;
    padding-left: 8px;
    &:hover {
      border: none;
      outline: none;
    }
  }
}

.disabled {
  cursor: not-allowed;
  color: #999;
  * {
    cursor: not-allowed;
    color: #999;
  }
}
</style>
