<template>
  <div class="x-checkbox align-center justify-between cursor-pointer px-2">
    <label :for="id" class="mr-2 text-999">{{ title }}</label>
    <input type="checkbox" :id="id" v-model="value" @input="onChange" />
  </div>
</template>

<script setup lang="ts">
import { nanoid } from "nanoid";
import { onMounted, ref } from "vue";
const emits = defineEmits(["update:value", "onChange"]);
const props = defineProps({
  title: String,
  value: Boolean,
});
const id = nanoid();
const value = ref();
onMounted(() => {
  value.value = props.value;
});

/**
 * todo:
 *
 * */
const onChange = () => {
  emits("update:value", !value.value);
  emits("onChange", !value.value);
};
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
</style>
