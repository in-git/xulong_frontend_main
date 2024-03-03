<template>
  <div>
    <TableHead title="Template List">
      <template #search>
        <a-flex :gap="8" justify="space-between" :align="'center'">
          <div class="flex gc-4 align-center">
            <div class="create px-12">
              <a-dropdown placement="bottomCenter">
                <div @click="createTemplate">
                  新建模板
                  <FormatPainterOutlined />
                </div>
                <template #overlay>
                  <a-menu>
                    <a-menu-item>本页打开</a-menu-item>
                    <a-menu-item>新窗口打开</a-menu-item>
                  </a-menu>
                </template>
              </a-dropdown>
            </div>
            <a-divider type="vertical"></a-divider>
            <a-select
              :options="scopeOptions"
              style="width: 120px"
              v-model:value="templateQuery.scope"
            ></a-select>
            <a-input-search
              placeholder="Please input template name"
              style="width: 200px"
              v-model:value="templateQuery.templateName"
              @search="loadTemplateData"
              allow-clear
            ></a-input-search>
            <a-divider type="vertical"></a-divider>
            <div>
              <a-tag class="mr-0">Resolution</a-tag>
              <a-select style="width: 120px"></a-select>
            </div>
          </div>
        </a-flex>
      </template>
      <a-popconfirm
        placement="bottom"
        title="Are you sure to do this?"
        ok-text="Yes"
        cancel-text="No"
        @confirm="confirm"
        :disabled="templateKeys.length === 0"
      >
        <a-button :disabled="templateKeys.length === 0" danger>Delete Selected</a-button>
      </a-popconfirm>
    </TableHead>
  </div>
</template>
<script setup lang="ts">
import { scopeOptions } from '@/data/options/management';
import TableHead from '@/views/components/table-head/TableHead.vue';
import { FormatPainterOutlined } from '@ant-design/icons-vue';
import { delTemplates, loadTemplateData, templateKeys, templateQuery } from '../table/data';

const confirm = () => {
  delTemplates();
};
const router = useRouter();
const createTemplate = () => {
  router.push('/painter');
};
</script>

<style lang="scss" scoped>
.create {
  background: var(--primary);
  color: white;
  cursor: pointer;
  border-radius: 2px;
}
</style>
