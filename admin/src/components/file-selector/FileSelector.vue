<template>
  <div class="file-selector fixed flex justify-center items-center flex-col" v-if="visible">
    <a-card class="wrapper w-[80vw] h-[90vh] overflow-y-auto">
      <div class="flex justify-between items-center mb-4">
        <div class="text-[1.5rem] font-bold">选择文件</div>
        <div class="system__icon" @click="visible = !visible">
          <CloseOutlined />
        </div>
      </div>
      <a-card>
        <!--  -->
        <a-form>
          <a-form-item label="素材尺寸">
            <a-radio-group
              v-model:value="query.sizeId"
              @change="listLibrary"
              :options="librarySizeData"
            ></a-radio-group>
          </a-form-item>
          <a-form-item label="素材名称">
            <a-input-search
              v-model:value="query.name"
              class="w-fit"
              @search="search"
            ></a-input-search>
          </a-form-item>
          <a-form-item>
            <div class="flex justify-between items-center">
              <div class="flex gap-4">
                <a-button @click="listLibrary">刷新</a-button>
              </div>
              <div>
                <a-pagination
                  v-model:current="query.pageNum"
                  :page-size="query.pageSize"
                  :total="query.total"
                  size="small"
                  @change="onChange"
                  responsive
                  showLessItems
                ></a-pagination>
              </div>
            </div>
          </a-form-item>
        </a-form>

        <ul class="flex-1 grid grid-cols-6" v-if="table.data.length > 0">
          <li v-for="item in table.data" :key="item.resId" class="cursor-pointer">
            <File :item="item"></File>
          </li>
        </ul>
        <a-empty v-else />
      </a-card>
      <div class="absolute right-4 bottom-4">
        <a-button type="primary">确定</a-button>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { libraryList, type Library } from '@/api/modules/data/library';
import { librarySizeList, type LibrarySize } from '@/api/modules/data/library.size';
import { useQuery, useTable } from '@/hooks/table';
import { CloseOutlined } from '@ant-design/icons-vue';

const librarySizeData = ref();
const visible = defineModel<boolean>('visible');
const query = useQuery<Library>({
  name: '',
  sizeId: '',
  pageSize: 3 * 6,
});
const table = useTable<Library>();

const listLibrary = async () => {
  table.value.loading = true;
  const { data } = await libraryList(query.value);
  table.value.data = data.rows;
  table.value.loading = false;
  query.value.total = data.total;
};
const listLibrarySize = async () => {
  const { data } = await librarySizeList({
    pageNum: 1,
    pageSize: 30,
  });
  librarySizeData.value = data.rows.map((e: LibrarySize) => {
    return {
      label: e.sizeDesc,
      value: e.sizeId,
    };
  });
};
const search = () => {
  query.value.pageNum = 1;
  listLibrary();
};

const onChange = (page: number, pageSize: number) => {
  query.value.pageSize = pageSize;
  query.value.pageNum = page;
  listLibrary();
};
defineProps<{
  type: string;
}>();

onMounted(() => {
  listLibrarySize();
  listLibrary();
});
</script>

<style lang="scss" scoped>
.file-selector {
  width: 100vw;
  height: 100vh;
  top: 0;
  left: 0;
  z-index: 10;
  background-color: var(--background-color);
}
</style>
