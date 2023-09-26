<template>
  <div class="h-100 px-16" style="background-color: #f8f8f8">
    <div>
      <a-form
        size="small"
        @submit="submit"
        :model="form"
        :label-col-props="{ span: 4 }"
      >
        <div>
          <div>
            <a-card class="mb-8">
              <a-form-item field="name" required :label="t['任务名称']">
                <a-input v-model="form.name" style="width: 200px" />
              </a-form-item>
            </a-card>
            <a-card class="mb-8">
              <a-form-item field="type" required :label="t['类型']">
                <a-radio-group
                  type="button"
                  v-model="form.type"
                  :options="planOptions"
                />
              </a-form-item>

              <div
                style="height: 120px; background-color: #f8f8f8"
                class="py-12"
              >
                <div v-if="form.type === '0'">
                  <a-form-item required :label="t['选择时间']" field="rangDate">
                    <a-range-picker show-time v-model="form.rangDate" />
                  </a-form-item>
                </div>
                <div v-if="form.type === '1'">
                  <a-form-item :label="t['每天']">
                    <a-time-picker
                      field="rangeTime"
                      type="time-range"
                      v-model="form.rangeTime"
                    />
                  </a-form-item>
                </div>
                <div v-if="form.type === '2'">
                  <a-form-item :label="t['自定义日期']">
                    <div>
                      <a-range-picker
                        field="rangDate"
                        show-time
                        v-model="form.rangDate"
                      />
                    </div>
                  </a-form-item>
                </div>

                <div v-if="form.type === '3'">
                  <a-form-item :label="t['每天']">
                    <a-time-picker
                      type="time-range"
                      v-model="form.rangeTime"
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
                <a-button @click="addALine">{{ t["新增一行"] }}</a-button>
              </div>
            </template>
            <!-- 动态新增组件 -->
            <div class="overflow" v-if="form.fields.length > 0">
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
                      :min="0"
                      :formatter="formatNumber"
                      :parser="parseNumber"
                      v-model="post.value"
                    ></a-input-number>
                    <a-select
                      style="width: 100px"
                      :options="typeOptions"
                      v-model="post.type"
                    >
                    </a-select>
                    <!-- <a-input-number mode="button" >
                    <template #suffix> % </template>
                  </a-input-number> -->
                    <a-button @click="handleDelete(index)">
                      {{ tc["删除"] }}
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
          <a-button type="primary" html-type="submit">{{ t['下一步'] }}</a-button>
        </div>
      </a-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { queryField } from "@/api/service/field/field";
import { onMounted, ref } from "vue";
import { planOptions, form, typeOptions } from "../index";
import WeekPicker from "./WeekPicker.vue";
import { SelectOptionData } from "@arco-design/web-vue";
import translate from "@/hook/useTranslate";
import { setStep } from "../step";

const t = translate("定时任务");
const tc = translate("公共模块");
const filedList = ref<SelectOptionData[]>([]);

const getFiled = () => {
  queryField({ orderByColumn: "create_time", fieldType: 1 }).then((res) => {
    res.data.map((item: any) => {
      filedList.value.push({
        value: item.fieldCode,
        label: item.fieldName,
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
  return isNaN(parsedValue) ? undefined : parsedValue;
};
const addALine = () => {
  form.value.fields.push({
    label: "",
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

const numberFormatter = () => {};
</script>

<style scoped lang="scss">
.overflow {
  overflow-y: scroll;
  max-height: 360px;
  overflow-x: hidden;
}
</style>
