<template>
  <div>
    <a-modal :title="t('Detail')" v-model:open="visible" width="70%" :footer="false">
      <a-result status="success" title="Success"></a-result>
      <a-form>
        <a-form-item :label="t('Client')">
          {{ data.clientTypeName }}
        </a-form-item>
        <a-form-item :label="t('Number of users')">
          {{ data.users.length }}
        </a-form-item>
        <a-card>
          <div class="flex gap-4">
            <a-form-item class="flex-1">
              <a-card :title="t('Relation')">
                <a-table size="small" :data-source="data.refs" :columns="refColumns"></a-table>
              </a-card>
            </a-form-item>
            <a-form-item class="flex-1">
              <a-card title="EXCEL">
                <a-tag v-for="item in data.excelColumn">
                  {{ Object.keys(item)[0] }}
                </a-tag>
                <a-empty v-if="data.excelColumn.length === 0" />
              </a-card>
            </a-form-item>
          </div>
        </a-card>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import axios from 'axios';
import type { MainForm } from '..';
import { refColumns } from './data';

const { t } = useI18n();
const visible = defineModel<boolean>('visible');
const props = defineProps<{
  data: MainForm;
}>();

const stop = async () => {
  try {
    const { data } = await axios.get(`/stop/${props.data.clientTypeName}`);
    visible.value = false;
  } catch (error) {}
};
</script>

<style lang="scss" scoped></style>
