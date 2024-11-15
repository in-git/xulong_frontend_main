<template>
  <div>
    <a-tree-select
      class="w-[200px]"
      v-model="selectedKeys"
      :data="themeCategoryList"
      :field-names="{
        key: 'id',
        title: 'label'
      }"
      @change="onChange"
      allow-clear
    ></a-tree-select>
  </div>
</template>

<script setup lang="ts">
import { fetchThemeCategory, themeCategoryList } from "@/api/selector/selector";
import { ENUM_DATA_SCOPE } from "@/enum/system.enum";
const props = defineProps<{
  scoped: ENUM_DATA_SCOPE;
}>();
const emit = defineEmits(["change"]);
const selectedKeys = defineModel<string>();
const onChange = () => {
  emit("change", selectedKeys.value);
};
onMounted(async () => {
  if (themeCategoryList.value.length === 0) {
    await fetchThemeCategory(props.scoped);
  }
});
</script>

<style lang="scss" scoped></style>
