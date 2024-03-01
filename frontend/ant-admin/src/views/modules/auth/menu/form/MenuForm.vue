<template>
  <div class="system-form">
    <a-space class="w-100" direction="vertical">
      <a-card>
        <h1 class="text-bold text-24">
          Edit
          <a-tag class="text-16">{{ menuQuery.menuName }}</a-tag>
        </h1>
      </a-card>
      <a-form layout="horizontal">
        <a-row :gutter="12">
          <a-col :span="12">
            <a-flex vertical :gap="12">
              <h4 class="text-bold text-18 px-12">Edit Menu Info</h4>
              <a-card :bodyStyle="{ height: '340px' }">
                <a-form-item label="Menu Name">
                  <div class="text-right">
                    <a-input v-model:value="menuForm.menuName" style="width: 200px"></a-input>
                  </div>
                </a-form-item>
                <a-divider></a-divider>
                <a-form-item label="Order">
                  <div class="text-right">
                    <a-input-number
                      v-model:value="menuForm.orderNum"
                      style="width: 200px"
                    ></a-input-number>
                  </div>
                </a-form-item>
                <a-divider></a-divider>
                <a-form-item label="Component">
                  <div class="text-right">
                    <a-input v-model:value="menuForm.component" style="width: 200px"></a-input>
                  </div>
                </a-form-item>
                <a-divider></a-divider>
                <a-form-item label="Type">
                  <div class="flex justify-right">
                    <div style="width: 200px">
                      <a-segmented
                        block
                        v-model:value="menuForm.menuType"
                        :options="menuTypeOptions"
                      />
                    </div>
                  </div>
                </a-form-item>
                <a-divider></a-divider>
                <a-form-item label="Visible">
                  <div class="flex justify-right">
                    <div style="width: 200px">
                      <a-segmented block v-model:value="menuForm.visible" :options="isOption" />
                    </div>
                  </div>
                </a-form-item>
                <a-divider></a-divider>
                <a-form-item label="Icon">
                  <div class="flex justify-right">
                    <a-popover
                      trigger="click"
                      :overlayInnerStyle="{ padding: 0 }"
                      v-model:open="popover"
                    >
                      <a-button>Select Icon</a-button>
                      <template #content>
                        <IconSelector
                          @close="popover = false"
                          v-model="menuForm.icon"
                        ></IconSelector>
                      </template>
                    </a-popover>
                  </div>
                </a-form-item>
              </a-card>
            </a-flex>
          </a-col>
          <a-col :span="12">
            <h4 class="text-bold text-18 px-12">Select Parent</h4>
            <div class="tree-data p-12">
              <a-tree
                blockNode
                class="w-100"
                :fieldNames="{
                  title: 'menuName',
                  key: 'menuId',
                }"
                :treeData="treeData"
              ></a-tree>
            </div>
          </a-col>
        </a-row>
        <a-divider></a-divider>
        <div class="text-center">
          <a-button type="primary">Save</a-button>
        </div>
      </a-form>
    </a-space>
  </div>
</template>

<script setup lang="ts">
import { isOption } from '@/data/options/system';
import { buildTree } from '@/utils/data/tree';
import IconSelector from '@/views/components/icon-selector/IconSelector.vue';
import { menuQuery, menuRawData } from '../table/data';
import { menuForm, menuTypeOptions } from './data';

const treeData = ref();
const popover = ref(false);
onMounted(() => {
  treeData.value = buildTree(menuRawData.value);
});
</script>

<style lang="scss" scoped>
::v-deep(.ant-form-item) {
  margin-bottom: 0;
}
::v-deep(.ant-divider-horizontal) {
  margin: 16px 0;
}
.tree-data {
  height: 340px;
  background: white;
  overflow-y: auto;
  margin-top: 12px;
}
</style>
