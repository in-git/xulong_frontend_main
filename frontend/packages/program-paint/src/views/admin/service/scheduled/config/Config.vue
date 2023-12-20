<template>
  <div class="h-100 px-16" style="background-color: #f8f8f8">
    <div>
      <a-form
        size="medium"
        :model="form"
        :label-col-props="{ span: 4 }"
        layout="vertical"
        @submit="submit"
      >
        <div>
          <div>
            <a-card class="mb-8" :title="t['任务名称']">
              <div class="flex flex-s">
                <a-form-item field="name" required :label="t['任务名称']">
                  <a-input v-model="form.name" style="width: 200px" />
                </a-form-item>
              </div>
            </a-card>
            <a-card class="mb-8" :title="t['选择时间']">
              <a-form-item field="type" required :label="t['类型']">
                <a-radio-group
                  v-model="form.type"
                  type="button"
                  :options="planOptions"
                />
              </a-form-item>

              <div
                style="height: 120px; background-color: #f8f8f8"
                class="py-12 flex flex-s"
              >
                <div v-if="form.type === '0'">
                  <a-form-item required :label="t['选择时间']" field="rangDate">
                    <a-range-picker v-model="form.rangDate" show-time />
                  </a-form-item>
                </div>
                <div v-if="form.type === '1'">
                  <a-form-item :label="t['每天']">
                    <a-time-picker
                      v-model="form.rangeTime"
                      field="rangeTime"
                      type="time-range"
                    />
                  </a-form-item>
                </div>
                <div v-if="form.type === '2'">
                  <a-form-item :label="t['自定义日期']">
                    <div>
                      <a-range-picker
                        v-model="form.rangDate"
                        field="rangDate"
                        show-time
                      />
                    </div>
                  </a-form-item>
                </div>

                <div v-if="form.type === '3'">
                  <a-form-item :label="t['每天']">
                    <a-time-picker
                      v-model="form.rangeTime"
                      type="time-range"
                      field="rangeTime"
                    />
                  </a-form-item>
                  <a-form-item :label="t['周期']">
                    <WeekPicker v-model="form.work" field="work" />
                  </a-form-item>
                </div>
              </div>
            </a-card>
          </div>

          <a-card class="flex-1" :title="t['动态字段']">
            <template #extra>
              <div>
                <a-button @click="addALine">{{ t['新增一行'] }}</a-button>
              </div>
            </template>
            <!-- 动态新增组件 -->
            <div v-if="form.fields.length > 0" class="overflow">
              <template v-for="(post, index) of form.fields" :key="index">
                <a-form-item :label="post.label">
                  <div class="flex gc-8 align-center">
                    <a-select
                      v-model="post.label"
                      :options="filedList"
                      style="width: 120px"
                    >
                    </a-select>
                    <a-input-number
                      v-model="post.value"
                      :step="0.01"
                      :min="0"
                    />
                    <a-select
                      v-model="post.type"
                      style="width: 100px"
                      :options="typeOptions"
                    >
                    </a-select>
                    <!-- <a-input-number mode="button" >
                    <template #suffix> % </template>
                  </a-input-number> -->
                    <a-button @click="handleDelete(index)">
                      <IconDelete />
                    </a-button>
                  </div>
                </a-form-item>
              </template>
            </div>
            <div v-else>
              <a-empty></a-empty>
            </div>
          </a-card>
        </div>
        <div class="flex justify-right mt-8">
          <a-button type="primary" html-type="submit">{{
            t['下一步']
          }}</a-button>
        </div>
      </a-form>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { queryField } from '@/api/service/field/field';
  import { onMounted, ref } from 'vue';
  import { SelectOptionData } from '@arco-design/web-vue';
  import translate from '@/hook/useTranslate';
  // eslint-disable-next-line import/no-cycle
  import { planOptions, form, typeOptions } from '../index';
  import WeekPicker from './WeekPicker.vue';
  // eslint-disable-next-line import/no-cycle
  import { setStep } from '../step';

  const t = translate('定时任务');
  const tc = translate('公共模块');
  const tt = translate('价签管理');
  const filedList = ref<SelectOptionData[]>([]);

  const getFiled = () => {
    queryField({ fieldType: 1, status: 0 }).then((res) => {
      res.data.forEach((item: any) => {
        console.log(tt.value[item.fieldName]);
        
        filedList.value.push({
          value: item.fieldCode,
          label: tt.value[item.fieldName],
        });
      });
    });
  };

  onMounted(() => {
    getFiled();
  });
  const formatNumber = (value: string) => {
    // 将数字转换为保留两位小数的字符串
    return parseFloat(value).toFixed(2);
  };
  const parseNumber = (value: string) => {
    // 将字符串解析为数字
    const parsedValue = parseFloat(value);

    // 如果解析失败，则返回 NaN
    // eslint-disable-next-line no-restricted-globals
    return isNaN(parsedValue) ? undefined : parsedValue;
  };
  const addALine = () => {
    form.value.fields.push({
      label: '',
      value: 1,
      type: 0,
    });
  };

  const handleDelete = (index: number) => {
    form.value.fields = form.value.fields.filter((_, i) => i !== index);
  };

  const submit = (data: any) => {
    if (data.errors) {
      return;
    }
    setStep(2);
  };
</script>

<style scoped lang="scss">
  .overflow {
    overflow-y: scroll;
    max-height: 350px;
    overflow-x: hidden;
  }
  input[type='number'] {
    border: 1px solid gray;
    height: 28px;
    border-radius: 2px;
  }
</style>
