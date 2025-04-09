<template>
  <div class="w-full">
    <div class="min-w-[240px] h-[400px] overflow-y-auto" v-if="mode === 'list'">
      <div>
        {{ t["当前门店"] }}
        <a-checkbox v-model="checkBoxValue" @change="setCurrent"></a-checkbox>
      </div>
      <a-divider></a-divider>
      <ul class="overflow-y-auto overflow-x-hidden grid grid-cols-2 gap-2 place-content-start">
        <li
          v-for="item in storeList"
          class="store-item"
          :class="{ active: selected === item.value }"
          :key="item.value"
          @click="onSelect(item.value)"
        >
          {{ item.label }}
        </li>
      </ul>
      <a-empty v-if="storeList.length === 0" class=""></a-empty>
    </div>

    <a-select
      @change="onSelect"
      v-else-if="mode === 'select'"
      :options="storeList"
      allowClear
      v-model="selected"
    >
    </a-select>
  </div>
</template>

<script setup lang="ts">
import { fetchStoreData, storeList } from "@/api/selector/selector";
import { userStore } from "@/store/modules/user/user";

const t = translate("公共模块");
const selected = defineModel<string>();
const emit = defineEmits(["change"]);
const checkBoxValue = ref();
const store = userStore();

const props = withDefaults(
  defineProps<{
    mode?: "select" | "list";
    allowSelectSelf?: boolean;
  }>(),
  {
    multiple: false,
    mode: "select",
    allowSelectSelf: true
  }
);
const setCurrent = () => {
  selected.value = store.user.deptId;
};
const onSelect = (data: any) => {
  selected.value = data;
  checkBoxValue.value = false;
  emit("change", data);
};
onMounted(() => {
  fetchStoreData();
});
</script>

<style lang="scss" scoped>
.active {
  background: var(--primary) !important;
  color: white !important;
}

.store-item {
  border: 1px solid #a8a8a8;
  @apply px-4 py-2 text-center cursor-pointer  hover:bg-slate-100;
}
</style>
