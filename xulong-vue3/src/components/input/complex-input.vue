<template>
  <div class="inline-block x-complex-input" :class="[{ disabled: disabled }]">
    <div class="inner px-2 justify-between">
      <label class="text-12" :for="id">{{ title }}</label>
      <input
        type="text"
        :id="id"
        @input="onInput"
        @change="$emit('onChange', value)"
        v-model="value"
        :disabled="disabled"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { nanoid } from "nanoid";
import { onMounted, ref } from "vue";
const emits = defineEmits(["update:value", "onInput", "onChange"]);
const props = defineProps({
  value: [String, Number],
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
  emits("onInput", value.value);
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
  .inner {
    border: 1px solid transparent;
    line-height: 32px;
    border-radius: $radius-small;
    &:hover {
      border: 1px solid #eee;
    }
  }
  label {
    width: 30px;
    display: inline-block;
    color: #aaa;
  }
  input {
    border: none;
    width: $input-width;
    font-size: 12px;
    &:active {
      border: none;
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
