<template>
  <div>
    <a-modal v-model:visible="modelValue" @ok="ok">
      <a-card title="请选择分类">
        <device-group v-model="selectedItems"></device-group>
      </a-card>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { changeTheme } from "@/api/service/lcd-device/lcd-device";
import { resp } from "@/utils/form";
import { ref } from "vue";

const props = defineProps<{
  themeId: string;
}>();
const modelValue = defineModel<boolean>("modelValue");

const selectedItems = ref<string[]>([]);

const ok = () => {
  resp(changeTheme, {
    labels: selectedItems.value,
    themeId: props.themeId
  });
};
</script>

<style lang="scss" scoped></style>
