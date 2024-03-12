<template>
  <div class="material-sidebar">
    <div>
      <a-card title="分类" :bordered="false">
        <div :selected-keys="currentLibrarySize">
          <ul class="list">
            <li
              v-for="item in list"
              :key="item.sizeId"
              class="flex justify-between align-center"
              :class="{ active: item.sizeId === currentLibrarySize?.sizeId }"
              @click="select(item)"
            >
              <div>{{ item.sizeDesc }}</div>
              <div class="actions flex gc-4 align-center">
                <IconEdit @click="edit(item)" />
                <InDelete>
                  <IconDelete />
                </InDelete>
              </div>
            </li>
          </ul>
        </div>

        <template #extra>
          <a-button type="text" @click="editSize">
            <icon-plus />
          </a-button>
        </template>
      </a-card>
    </div>
    <a-modal v-model:visible="visible" unmount-on-close title="编辑表单" :footer="false">
      <LibrarySizeVue ref="librarySizeRef"></LibrarySizeVue>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { librarySizeList } from "@/api/service/library/size";
import { LibrarySize } from "@/api/service/library/types";
import InDelete from "@/views/admin/components/InDelete.vue";
import { nextTick, onMounted, ref } from "vue";
import { currentLibrarySize } from "./data";
import LibrarySizeVue from "./form/LibrarySize.vue";

const librarySizeRef = ref();
const list = ref<LibrarySize[]>([]);
const visible = ref(false);

const edit = (item: LibrarySize) => {
  currentLibrarySize.value = item;
  visible.value = true;
};

const getList = () => {
  librarySizeList().then((res) => {
    list.value = res.rows;
    if (list.value.length > 0) {
      currentLibrarySize.value = list.value[0]!;
    }
  });
};

const editSize = () => {
  visible.value = true;
  currentLibrarySize.value = undefined;
  nextTick(() => {
    if (librarySizeRef.value) {
      librarySizeRef.value.clear();
    }
  });
};

onMounted(() => {
  getList();
});

const select = (item: LibrarySize) => {
  currentLibrarySize.value = item;
};
</script>

<style lang="scss" scoped>
.material-sidebar {
  flex-basis: 320px;
  background: var(--color-neutral-2);
  border-radius: 4px;
  border: 1px solid #eee;
  min-width: 320px;
  .folder-head {
    line-height: 32px;
    border-bottom: 1px solid #eee;
    background-color: var(--color-neutral-1);
  }

  .active {
    background: var(--primary);
    color: white;
  }
  .list {
    li {
      padding: 4px 12px;
      cursor: pointer;
      margin-bottom: 4px;
      border-radius: 4px;
      &:hover {
        .actions {
          opacity: 1;
        }
      }
    }
    .actions {
      opacity: 0;
    }
  }
}
</style>
