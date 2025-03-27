<template>
  <div class="h-full">
    <a-card
      title="选择皮肤"
      :loading="table.loading"
      :bodyStyle="{
        height: '100%'
      }"
    >
      <div class="flex justify-between gap-2 mb-4">
        <div class="w-fit">
          <a-input-search
            placeholder="请输入皮肤名称"
            @keydown.enter="search"
            @search="search"
            allow-clear
            v-model="query.skinName"
          ></a-input-search>
        </div>
        <div class="flex">
          <a-button @click="getSkin">
            <IconRefresh />
          </a-button>
          <a-pagination
            v-model="query.pageNum"
            :pageSize="query.pageSize"
            :total="query.total"
          ></a-pagination>
        </div>
      </div>
      <ul class="ul-grid" :class="[cols]" v-if="table.data.length > 0">
        <li
          :class="{ active: item.skinId === current?.skinId }"
          v-for="item in table.data"
          @click="selectSkin(item)"
        >
          <img :src="item.skinList[0]?.background" />
          <div class="actions absolute top-4 right-4">
            <a-button shape="circle" @click="preview(item)">
              <IconEye />
            </a-button>
          </div>
          <div class="text-[18px] absolute top-4 left-4 text-white">
            {{ item.skinName }}
          </div>
        </li>
      </ul>
      <a-empty v-else />
    </a-card>
    <a-image-preview-group
      v-model:visible="visible"
      infinite
      :srcList="current?.skinList.map((v) => v.background)"
    />
  </div>
</template>

<script setup lang="ts">
import { ISkin, listSkins } from "@/api/service/skin";

const emit = defineEmits(["select"]);
const skinId = defineModel<string>();
const props = withDefaults(
  defineProps<{
    themeId?: string;
    cols: string;
  }>(),
  {
    cols: "grid-cols-4"
  }
);

const visible = ref();
const current = ref<ISkin>();
const query = useQuery<ISkin>({
  pageSize: 50
});
const table = useTable<ISkin>();

const getSkin = async () => {
  table.value.loading = true;
  const data = await listSkins(query.value);
  table.value.data = data.rows;
  table.value.loading = false;
  query.value.total = data.total;
};

const search = () => {
  query.value.pageNum = 1;
  getSkin();
};
onMounted(() => {
  if (props.themeId) query.value.groupsId = props.themeId;
  getSkin();
});

const selectSkin = (item: ISkin) => {
  current.value = item;
  skinId.value = item.skinId;
  emit("select", item);
};
const preview = (item: ISkin) => {
  selectSkin(item);
  visible.value = true;
};
</script>

<style lang="scss" scoped>
.ul-grid {
  @apply grid sm:gap-4 gap-2;
  li {
    @apply flex flex-col overflow-hidden relative cursor-pointer text-center bg-slate-300;

    img {
      @apply object-contain;
      width: 100%;
      height: 180px;
    }
  }
}

.active {
  outline: 2px solid var(--primary);
}
</style>
