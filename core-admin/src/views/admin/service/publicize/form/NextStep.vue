<template>
  <div class="flex justify-right g-12">
    <div class="text-right mt-12">
      <a-button :disabled="index === 1" @click="preStep"> {{ tc["上一步"] }} </a-button>
    </div>
    <div class="text-right mt-12">
      <a-button :disabled="index === 3" @click="nextStep"> {{ tc["下一步"] }} </a-button>
    </div>
    <div v-if="index === 3" class="text-right mt-12">
      <a-button :loading="loading" type="primary" html-type="submit"> {{ tc["保存"] }} </a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { ref, watch } from "vue";

const tc = translate("公共模块");
const index = ref(0);
const emit = defineEmits(["update:step"]);
const props = defineProps<{
  step: number;
  loading: boolean;
}>();

const nextStep = () => {
  if (index.value === 3) return;
  index.value += 1;
  emit("update:step", index.value);
};
const preStep = () => {
  index.value -= 1;
  emit("update:step", index.value);
};

watch(
  props,
  () => {
    index.value = props.step;
  },
  {
    deep: true
  }
);
</script>

<style lang="scss" scoped></style>
