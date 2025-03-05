<template>
  <div>
    <a-modal :title="t('Detail')" v-model:open="visible" width="70%" :footer="false">
      <a-result status="success" title="Success"></a-result>
      <a-form v-if="data">
        <a-form-item :label="t('Client')">
          {{ data.clientTypeName }}
        </a-form-item>
        <a-form-item :label="t('Number of users')">
          {{ data.users.length }}
        </a-form-item>
        <a-card>
          <div>
            <a-form-item class="flex-1">
              <a-card :title="t('Relation')">
                <a-table size="small" :data-source="data.refs" :columns="refColumns"></a-table>
              </a-card>
            </a-form-item>
            <a-form-item class="flex-1" v-if="data.excelColumn.length > 0">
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
import { refColumns } from './data';
import type { AbutmentResponse } from '@/api/modules/types';

const { t } = useI18n();
const visible = defineModel<boolean>('visible');
const props = defineProps<{
  data?: AbutmentResponse;
}>();
</script>

<style lang="scss" scoped></style>
