<template>
  <div class="system-form">
    <a-space class="w-100" direction="vertical">
      <a-card>
        <h1 class="text-bold text-24">
          Edit
          <a-tag class="text-16">{{ menuForm.menuName }}</a-tag>
        </h1>
      </a-card>
      <a-form layout="horizontal" @finish="submit" :model="menuForm">
        <a-row :gutter="12">
          <a-col :span="24">
            <a-flex vertical :gap="12">
              <a-card title="Edit Menu Info">
                <a-form-item label="Menu Name" required name="menuName">
                  <div class="text-right">
                    <a-input v-model:value="menuForm.menuName" style="width: 200px"></a-input>
                  </div>
                </a-form-item>
                <a-divider></a-divider>
                <a-form-item label="Order" required name="orderNum">
                  <div class="text-right">
                    <a-input-number
                      v-model:value="menuForm.orderNum"
                      style="width: 200px"
                    ></a-input-number>
                  </div>
                </a-form-item>
                <a-divider></a-divider>

                <a-form-item label="Type" required name="menuType">
                  <div class="flex justify-right">
                    <div style="width: 200px" class="flex justify-right">
                      <a-segmented
                        button-style="solid"
                        v-model:value="menuForm.menuType"
                        :options="menuTypeOptions"
                      />
                    </div>
                  </div>
                </a-form-item>
                <a-divider></a-divider>
                <a-form-item label="Visible" required name="visible">
                  <div class="flex justify-right">
                    <div style="width: 200px" class="flex justify-right">
                      <a-radio-group v-model:value="menuForm.visible" :options="isOption" />
                    </div>
                  </div>
                </a-form-item>
                <a-divider></a-divider>
                <a-form-item label="Auth" required name="perms">
                  <div class="flex justify-right">
                    <div style="width: 200px" class="flex justify-right">
                      <a-input v-model:value="menuForm.perms" :options="isOption" />
                    </div>
                  </div>
                </a-form-item>
                <a-divider></a-divider>
                <a-form-item label="Icon" required>
                  <div class="flex justify-right">
                    <a-popover
                      trigger="click"
                      :overlayInnerStyle="{ padding: 0 }"
                      v-model:open="popover"
                    >
                      <a-input v-model:value="menuForm.icon" style="width: 200px"></a-input>
                      <template #content>
                        <IconSelector
                          @close="popover = false"
                          v-model="menuForm.icon"
                        ></IconSelector>
                      </template>
                    </a-popover>
                  </div>
                </a-form-item>
                <a-divider></a-divider>
                <a-form-item label="Parent" name="parentId" required>
                  <div class="flex justify-right">
                    <div style="width: 200px" class="flex justify-right">
                      <a-segmented v-model:value="parentSelector" :options="parentOptions" />
                    </div>
                  </div>
                </a-form-item>
              </a-card>
            </a-flex>
            <a-card title="Category Config" v-if="menuForm.menuType === 'C'" class="mt-8">
              <a-form-item label="Router Path" required>
                <div class="text-right">
                  <a-input v-model:value="menuForm.path" style="width: 200px"></a-input>
                </div>
              </a-form-item>
              <a-divider></a-divider>
              <a-form-item label="Component" required>
                <div class="text-right">
                  <a-input v-model:value="menuForm.component" style="width: 200px"></a-input>
                </div>
              </a-form-item>
            </a-card>
          </a-col>
          <a-col :span="24" class="mt-12" v-if="parentSelector === '1'">
            <a-card>
              <template #title>
                <h4 class="text-999 text-18">Select Parent</h4>
              </template>

              <div class="tree-data">
                <a-tree
                  blockNode
                  class="w-100"
                  v-model:selected-keys="selectedKeys"
                  :fieldNames="{
                    title: 'menuName',
                    key: 'menuId',
                  }"
                  @select="checkParent"
                  :treeData="treeData"
                ></a-tree>
              </div>
            </a-card>
          </a-col>
        </a-row>
        <SaveVue :mode="!!menuForm.menuId"></SaveVue>
      </a-form>
    </a-space>
  </div>
</template>

<script setup lang="ts">
import { addMenu, updateMenu } from '@/api/modules/auth/menu/menu';
import { closeWin } from '@/data/config/window';
import { isOption } from '@/data/options/system';
import { buildTree } from '@/utils/data/tree';
import IconSelector from '@/views/components/icon-selector/IconSelector.vue';
import SaveVue from '@/views/components/save/Save.vue';
import { message } from 'ant-design-vue';
import { menuRawData } from '../table/data';
import { menuForm, menuTypeOptions, parentOptions } from './data';

const parentSelector = ref('0');

const selectedKeys = ref<string[]>([]);
const treeData = ref();
const popover = ref(false);

const checkParent = (checked: any) => {
  console.log(checked);
  menuForm.value.parentId = checked[0] || '0';
};
const submit = async () => {
  let result = undefined;
  if (menuForm.value.menuId) {
    result = await updateMenu(menuForm.value);
  } else {
    result = await addMenu(menuForm.value);
  }

  message.success(result.data.msg);
  closeWin('menu');
};

watch(
  menuForm,
  () => {
    treeData.value = buildTree(menuRawData.value);
    selectedKeys.value = [menuForm.value.parentId];
    console.log(menuForm.value.parentId);

    parentSelector.value = menuForm.value.parentId === '0' ? '0' : '1';
  },
  {
    deep: true,
    immediate: true,
  },
);
</script>

<style lang="scss" scoped>
::v-deep(.ant-form-item) {
  margin-bottom: 0;
}
::v-deep(.ant-divider-horizontal) {
  margin: 14px 0;
}
.tree-data {
  height: 340px;
  background: white;
  overflow-y: auto;
}
</style>
