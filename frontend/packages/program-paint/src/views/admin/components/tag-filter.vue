<template>
  <div>
    <a-popover trigger="click" position="bl" :title="t['筛选']">
      <a-button size="mini">
        <IconFilter />
      </a-button>
      <template #content>
        <a-space style="width: 400px" fill direction="vertical" size="medium">
          <a-row :align="'center'">
            <a-col :span="8"> {{ t['价签尺寸'] }} </a-col>
            <a-col :span="16" class="flex">
              <a-select
                v-model="queryConfig.resolutionId"
                :options="ratioList"
                size="mini"
                @change="ok"
              ></a-select>
            </a-col>
          </a-row>
          <a-row :align="'center'">
            <a-col :span="8"> {{ t['状态'] }}</a-col>
            <a-col :span="16">
              <a-radio-group
                v-model="queryConfig.status"
                size="mini"
                direction="horizontal"
                @change="ok"
              >
                <a-radio :value="'1'">{{ t['离线'] }}</a-radio>
                <a-radio :value="'0'">{{ t['在线'] }}</a-radio>
                <a-radio :value="''">{{ t['全部'] }}</a-radio>
              </a-radio-group>
            </a-col>
          </a-row>
          <a-row :align="'center'">
            <a-col :span="8"> {{ t['页数'] }}</a-col>
            <a-col :span="16">
              <a-radio-group
                v-model="queryConfig.pageSize"
                size="mini"
                direction="horizontal"
                @change="ok"
              >
                <a-radio
                  v-for="item in [1, 5, 10]"
                  :key="item"
                  :value="item * 10"
                >
                  {{ item * 10 }}
                </a-radio>
              </a-radio-group>
            </a-col>
          </a-row>
        </a-space>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
  import translate from '@/hook/useTranslate';
  import { SelectOption } from '@arco-design/web-vue';
  import { onMounted, ref } from 'vue';

  const t = translate('价签管理');
  const queryConfig = ref({
    resolutionId: '',
    status: '',
    pageSize: 10,
  });
  const props = defineProps<{
    ratioList: Array<SelectOption>;
    query: any;
  }>();
  const emit = defineEmits(['update:query', 'ok']);
  onMounted(() => {
    queryConfig.value = props.query;
  });
  const ok = () => {
    emit('update:query', queryConfig.value);
    emit('ok');
  };
</script>

<style lang="scss" scoped></style>
