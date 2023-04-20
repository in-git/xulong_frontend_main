<template>
  <div class="inline-flex justify-between align-center px-16 gc-4 color-input">
    <label :for="id" class="text-12 text-999 text-nowrap">{{title}}</label>
    <input type="color" v-model="newVal" :id="id" @change="onChange" />
  </div>
</template>

<script setup lang="ts">
import { nanoid } from "nanoid";
import { ref, watch } from "vue";
var id = nanoid();
var newVal = ref();
var emits = defineEmits(["update:value", "onChange"]);
var props = defineProps({
  title: String,
  value: {
    type:String,

  },
});

function onChange() {
  emits("onChange", newVal.value);
  emits("update:value", newVal.value);
}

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
  name: "x-color-input",
};
</script>

<style lang="scss" scoped>
.color-input {
  height: $item-height;
  line-height: $item-height;
  border: 1px solid transparent;
  border-radius: $radius-small;
  width: 100px;
  input {
    margin: 0;
    padding: 0;
    border: none;
    vertical-align: bottom;
    height: 16px;
    border-radius: $radius-small;
  }
  &:hover {
    border: 1px solid #eee;
  }
}
</style>