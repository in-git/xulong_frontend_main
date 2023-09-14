<template>
  <div class="x-input">
    <input :value="newVal" :placeholder="placeholder" />
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from "vue";
var emits = defineEmits(["update:value"]);
const newVal = ref();
const props = defineProps({
  value: {
    type: [Number, String],
  },
  placeholder: String,
});
watch(props, (value) => {
  newVal.value = value;
  emits("update:value", value);
});
</script>
<script lang="ts">
export default {
  name: "x-input",
};
</script>

<style lang="scss" scoped>
.x-input {
  width: 100px;
  height: $item-height;
  line-height:  $item-height;
  display: inline-block;
  vertical-align: middle;
  border: 1px solid #eee;
  text-align: center;
  input{
    padding: 0 4px;
    text-align: center;
    width: 100%;
    height: 100%;
    line-height: $item-height;
  }
  &::placeholder {
    color: #999;
  }
}
</style>
