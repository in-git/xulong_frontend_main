<template>
  <div class="card pb-2 flex gap-2" :bordered="false" :loading="libraryTable.loading">
    <Category />
    <div v-if="libraryTable.data.length > 0" class="grid grid-cols-5 w-full gap-2">
      <div v-for="(item, key) in libraryTable.data" :key="key">
        <FileItem
          v-bind:item="item"
          @edit="editLibrary(item.resId)"
          @del="delLibrary(item.sizeId)"
          allow-edit
        />
      </div>
    </div>
    <a-empty v-else></a-empty>
  </div>
</template>

<script setup lang="ts">
import { delLibrary, editLibrary, listLibrary, listLibrarySize, resetQuery } from "../data/curd";
import { libraryTable } from "../data/table";
import Category from "./Category.vue";

onMounted(async () => {
  await listLibrary();
  await listLibrarySize();
});

onUnmounted(() => {
  resetQuery();
});
</script>

<style lang="scss" scoped>
::v-deep(.arco-card-meta-footer) {
  margin-top: 8px;
}

.media {
  height: 160px;
  overflow: hidden;
  padding: 0 0;
  display: flex;
  place-items: center;
  place-content: center;
  overflow: hidden;
  width: 100%;
  background: #00000009;

  img,
  video {
    width: 100%;
    height: 80%;
    object-fit: contain;
  }
}

.reject {
  background: #f8f5f2;
  color: red;
}

.audit {
  background: #f8f5f2;
  color: orange;
}

.material-title {
  width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
}

.image-card {
  .actions {
    opacity: 0;

    .icon {
      width: 24px;
      height: 24px;
      display: flex;
      place-items: center;
      place-content: center;
      border-radius: 50%;
      color: white;
    }
  }

  .info {
    opacity: 0;
  }

  &:hover {
    .actions {
      opacity: 1;
    }

    .info {
      opacity: 1;
    }
  }
}
</style>
