<template>
  <div class="material-sidebar">
    <div>
      <a-card title="分类" :bordered="false">
        <div :selected-keys="currentLibrarySize">
          <ul v-if="sizeList.length > 0" class="list">
            <li
              v-for="item in sizeList"
              :key="item.sizeId"
              class="flex justify-between align-center"
              :class="{ active: item.sizeId === currentLibrarySize?.sizeId }"
              @click="select(item)"
            >
              <div>{{ item.sizeDesc }}</div>
              <div v-auth class="actions flex gc-4 align-center">
                <IconEdit @click="edit(item)" />
                <InDelete @ok="deleteItem(item)">
                  <IconDelete />
                </InDelete>
              </div>
            </li>
          </ul>
          <div v-else>
            <a-empty />
          </div>
        </div>

        <template #extra>
          <div v-auth>
            <a-button type="text" @click="editSize">
              <icon-plus />
            </a-button>
          </div>
        </template>
      </a-card>
    </div>
    <a-modal v-model:visible="visible" unmount-on-close title="编辑表单" :footer="false">
      <LibrarySizeVue ref="librarySizeRef" @close="submit"></LibrarySizeVue>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { deleteLibrarySize, librarySizeList } from "@/api/service/library/size";
import { LibrarySize } from "@/api/service/library/types";
import InDelete from "@/views/admin/components/InDelete.vue";
import { Message } from "@arco-design/web-vue";
import { nextTick, onMounted, ref } from "vue";
import { currentLibrarySize, sizeList } from "./data";
import LibrarySizeVue from "./form/LibrarySize.vue";

const librarySizeRef = ref();

const visible = ref(false);

const edit = (item: LibrarySize) => {
  currentLibrarySize.value = item;
  visible.value = true;
};

const getList = () => {
  librarySizeList().then((res) => {
    sizeList.value = res.rows;
    if (sizeList.value && sizeList.value.length > 0) {
      currentLibrarySize.value = sizeList.value[0]!;
    }
  });
};
const submit = () => {
  visible.value = false;
  getList();
};
const deleteItem = async (item: LibrarySize) => {
  const { msg } = await deleteLibrarySize([item.sizeId]);
  Message.success(msg);
  getList();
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
