<template>
  <div>
    <a-select allowClear v-model="model" class="w-full" :disabled="disabled">
      <a-option
        @click="select(item)"
        :value="item.groupsId"
        :label="item.name"
        v-for="item in lcdThemeCategoryList"
      >
      </a-option>
    </a-select>
  </div>
</template>

<script setup lang="ts">
import { fetchLCDThemeCategory, lcdThemeCategoryList } from "@/api/selector/selector";
import { QueryTheme } from "@/api/service/theme/types";
const model = defineModel<string>();

const emit = defineEmits(["change"]);

defineProps<{
  disabled?: boolean;
}>();
onMounted(() => {
  fetchLCDThemeCategory();
});

const select = (item: QueryTheme) => {
  model.value = item.groupsId;
  emit("change", item);
};
</script>

<style lang="scss" scoped></style>
