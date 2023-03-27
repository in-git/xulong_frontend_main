<template>
  <div
    class="x-checkbox align-center justify-between cursor-pointer px-16"
    :class="klass"
  >
    <label :for="id" class="mr-2 text-999">{{ title }}</label>
    <input
      :disabled="disabled"
      type="checkbox"
      :id="id"
      v-model="value"
      @input="onChange"
    />
  </div>
</template>

<script setup lang="ts">
import { filterBoolean } from "@/utils/utils";
import { nanoid } from "nanoid";
import { computed, onMounted, ref, watch } from "vue";
const emits = defineEmits(["update:value", "onChange"]);
const props = defineProps({
  title: String,
  value: Boolean,
  disabled: Boolean,
});
const id = nanoid();
const value = ref();
watch(props, () => {
  value.value = props.value;
},{
  immediate:true
});
/**
 * todo:
 *
 * */
const onChange = () => {
  emits("update:value", !value.value);
  emits("onChange", !value.value);
};
const klass = computed(() => {
  return [filterBoolean(props.disabled, "disabled")];
});
</script>
<script lang="ts">
export default {
  name: "x-checkbox",
};
</script>

<style lang="scss" scoped>
.x-checkbox {
  line-height: 32px;
  display: inline-flex;
  color: #333;

  label {
    vertical-align: baseline;
    font-size: 12px;
  }
}
.disabled {
  * {
    color: #999;
  }
}
</style>
