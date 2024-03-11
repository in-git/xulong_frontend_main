<template>
  <div class="system-form relative">
    <a-form
      layout="horizontal"
      @finish="submit"
      :model="menuForm"
      :label-col="{
        span: 6,
      }"
      :wrapper-col="{
        span: 16,
        offset: 2,
      }"
    >
      <a-space class="w-100" direction="vertical">
        <div class="form-head">
          <a-card>
            <a-flex justify="space-between" :align="'center'">
              <h1 class="text-bold text-24">
                Edit
                <a-tag class="text-16">{{ menuForm.menuName }}</a-tag>
              </h1>
              <FormSave :mode="menuForm.menuId"></FormSave>
            </a-flex>
          </a-card>
        </div>

        <a-row :gutter="12">
          <a-col :span="16">
            <a-flex vertical :gap="12">
              <a-card title="Edit Menu Info">
                <a-form-item label="Menu Name" required name="menuName">
                  <div>
                    <a-input
                      placeholder="Please enter menu name"
                      v-model:value="menuForm.menuName"
                    ></a-input>
                  </div>
                </a-form-item>

                <a-form-item label="Order" required name="orderNum">
                  <div class="text-right">
                    <a-input-number v-model:value="menuForm.orderNum"></a-input-number>
                  </div>
                </a-form-item>

                <a-form-item label="Type" required name="menuType">
                  <div class="flex justify-right">
                    <div>
                      <a-segmented
                        button-style="solid"
                        v-model:value="menuForm.menuType"
                        :options="menuTypeOptions"
                      />
                    </div>
                  </div>
                </a-form-item>

                <a-form-item label="Visible" required name="visible">
                  <div class="flex justify-right">
                    <div>
                      <a-radio-group v-model:value="menuForm.visible" :options="isOption" />
                    </div>
                  </div>
                </a-form-item>

                <a-form-item label="Icon" required>
                  <div class="flex justify-right">
                    <a-popover
                      trigger="click"
                      :overlayInnerStyle="{ padding: 0 }"
                      v-model:open="popover"
                    >
                      <a-input v-model:value="menuForm.icon"></a-input>
                      <template #content>
                        <IconSelector
                          @close="popover = false"
                          v-model="menuForm.icon"
                        ></IconSelector>
                      </template>
                    </a-popover>
                  </div>
                </a-form-item>

                <a-form-item label="Auth" name="perms">
                  <div>
                    <a-input v-model:value="menuForm.perms" :options="isOption" />
                  </div>
                </a-form-item>

                <a-form-item label="Parent" name="parentId" required>
                  <div class="flex justify-right">
                    <div>
                      <a-segmented v-model:value="parentSelector" :options="parentOptions" />
                    </div>
                  </div>
                </a-form-item>
                <Transition name="fade">
                  <div v-if="menuForm.menuType === 'C'">
                    <a-form-item label="Router Path" required>
                      <div>
                        <a-input v-model:value="menuForm.path"></a-input>
                      </div>
                    </a-form-item>

                    <a-form-item label="Component" required>
                      <div>
                        <a-input v-model:value="menuForm.component"></a-input>
                      </div>
                    </a-form-item>
                  </div>
                </Transition>
              </a-card>
            </a-flex>
          </a-col>

          <a-col :span="8">
            <a-card v-if="parentSelector === '1'">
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
            <a-card v-else>
              <a-result>
                <template #title>
                  <div class="text-12">At the top of this menu is the home page</div>
                </template>
                <template #icon>
                  <HomeFilled />
                </template>
              </a-result>
            </a-card>
          </a-col>
        </a-row>
      </a-space>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { addMenu, updateMenu } from '@/api/modules/auth/menu/menu';
import { closeWin } from '@/data/config/window';
import { isOption } from '@/data/options/system';
import { buildTree } from '@/utils/data/tree';
import IconSelector from '@/views/components/icon-selector/IconSelector.vue';

import FormSave from '@/views/components/form-save/FormSave.vue';
import { message } from 'ant-design-vue';
import { menuRawData } from '../table/data';
import { menuForm, menuTypeOptions, parentOptions } from './data';

const parentSelector = ref('0');

const selectedKeys = ref<string[]>([]);
const treeData = ref();
const popover = ref(false);

const checkParent = (checked: any) => {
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
    parentSelector.value = menuForm.value.parentId === '0' ? '0' : '1';
  },
  {
    deep: true,
    immediate: true,
  },
);
</script>

<style lang="scss" scoped>
.tree-data {
  height: 340px;
  background: white;
  overflow-y: auto;
}
.text-orange {
  color: orange;
}
</style>
