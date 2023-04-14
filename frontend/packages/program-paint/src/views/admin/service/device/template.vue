<template>
  <div class="template-list">
    <a-card>
      <template #title>
        <div class="card-header">模板列表</div>
      </template>
      <ul class="grid-list">
        <li
          v-for="item in templateList"
          class="cursor-pointer p-4"
          :class="{ active: current === item }"
          @click="selectItem(item)"
        >
          <a-image
            alt="dessert"
            :src="item.imgSrc"
            width="100%"
            height="100px"
            :preview="false"
            :description="item.templateName"
          >
          </a-image>
        </li>
      </ul>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listTemplate } from "@/api/service/template/template";
import { ITemplate } from "@/api/service/template/types";
import { onMounted } from "vue";
import { ref } from "vue";
const current = ref<Partial<ITemplate>>({});

const templateList = ref<Array<ITemplate>>([]);
onMounted(() => {
  listTemplate({ pageSize: 20 }).then((res) => {
    templateList.value = res.rows;
  });
});
/**
 * todo:
 *
 * */
const selectItem = (item: any) => {
  current.value = item;
};
</script>

<style lang="scss" scoped>
.template-list {
  .card-header {
    position: sticky;
    top: 0;
  }

  .grid-list {
    height: calc(100vh - 190px);
    overflow-y: auto;
    width: fit-content;
    display: grid;
    grid-template-columns: repeat(2, 200px);
    column-gap: 20px;
    row-gap: 20px;
  }
  li.active {
    border: 1px dashed rgb(var(--primary-6));
    ::v-deep(.arco-image) {
      filter: opacity(1) !important;
    }
  }
  li {
    ::v-deep(.arco-image) {
      filter: grayscale(100%) !important;
    }
    border: 1px solid transparent;
  }
}
</style>
