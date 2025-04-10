<template>
  <div class="w-full">
    <div class="min-w-[240px] overflow-y-auto" v-if="mode === 'list'">
      <a-input-search
        class="mb-2"
        placeholder="请输入门店名称"
        allowClear
        v-model="query.storeName"
        @search="search"
        @keydown.enter="search"
      ></a-input-search>
      <x-table
        @getList="getList"
        @search="search"
        :columns="formatColumns(columns, '门店管理')"
        :table="table"
        :query="query"
        @select="onSelect"
      ></x-table>
    </div>

    <a-select
      @change="onSelect"
      v-else-if="mode === 'select'"
      :options="computedList"
      allowClear
      v-model="selected"
    >
    </a-select>
  </div>
</template>

<script setup lang="ts">
import { fetchStoreData, storeList } from "@/api/selector/selector";
import { listStore } from "@/api/service/store/store";
import { IStore } from "@/api/service/store/types";
import { userStore } from "@/store/modules/user/user";
import { formatColumns } from "@/utils/form";

const t = translate("公共模块");
const selected = defineModel<string>();
const emit = defineEmits(["change"]);
const store = userStore();
const query = useQuery<IStore>({
  pageSize: 10
});
const table = useTable<IStore>({
  rowKey: "id"
});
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
const search = () => {
  query.value.pageNum = 1;
  getList();
};
const getList = async () => {
  const data = await listStore(query.value);
  table.value.data = data.rows;

  table.value.data.unshift({
    id: store.user.deptId,
    parentId: "",
    storeName: "本门店",
    storeManager: store.user.userName,
    telephone: "",
    equipmentCount: null,
    createTime: "",
    username: "",
    password: "",
    userId: "",
    storeNo: store.user.storeNo
  });
  query.value.total = data.total;
};
const columns: any[] = [
  { title: "门店名称", dataIndex: "storeName" },
  { title: "门店管理者", dataIndex: "storeManager" },
  { title: "编码", dataIndex: "storeNo" }
];

const onSelect = (data: any) => {
  if (props.mode === "list") {
    selected.value = data.rowKey;
  }
  emit("change", data);
};

onMounted(() => {
  if (props.mode === "list") {
    getList();
  } else {
    fetchStoreData();
  }
});

const computedList = computed(() => {
  storeList.value;
  return storeList.value;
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
