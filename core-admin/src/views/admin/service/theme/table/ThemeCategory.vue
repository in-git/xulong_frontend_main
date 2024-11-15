<template>
  <div>
    <a-radio-group v-model="modalValue" :options="list" @change="onChange"></a-radio-group>
  </div>
</template>

<script setup lang="ts">
import { themeCategoryTree } from "@/api/service/theme/theme";
import { ENUM_DATA_SCOPE } from "@/enum/system.enum";
import { RadioOption } from "@arco-design/web-vue/es/radio/interface";

const emit = defineEmits(["change"]);
const modalValue = defineModel<string>();
const list = ref<RadioOption[]>([]);
const onChange = () => {
  emit("change");
};
const getData = async () => {
  if (list.value.length > 0) return;
  const data = await themeCategoryTree(ENUM_DATA_SCOPE.ALL);
  console.log(data.data);

  list.value = data.data.map((v: any) => {
    return {
      label: v.label,
      value: v.label
    };
  });
};
onMounted(() => {
  getData();
});
</script>

<style lang="scss" scoped></style>
