<template>
  <div class="h-100" style="background-color: #f8f8f8">
    <div class="text-16 px-12 pt-24">基础配置</div>

    <a-divider />

    <div>
      <a-form size="small" :model="form" @submit="handleSubmit">
        <div>
          <FormCard title="任务名" class="pt-24">
            <a-form-item field="name" tooltip="任务名称" label="任务名">
              <a-input
                placeholder="请输入任务名"
                v-model="form.name"
                style="width: 200px"
              />
            </a-form-item>
          </FormCard>
        </div>
        <FormCard title="任务类型">
          <a-form-item field="type" label="类型">
            <a-radio-group
              type="button"
              v-model="form.type"
              :options="planOptions"
            />
          </a-form-item>

          <div style="height: 120px; background-color: #f8f8f8" class="py-12">
            <a-form-item label="选择时间">
              <div>
                <a-time-picker
                  type="time-range"
                  style="width: 280px"
                  v-model="form.rangeTime"
                />
              </div>
            </a-form-item>
            <div v-if="form.type === '0'">
              <a-form-item label="开始日期">
                <div>
                  <a-range-picker
                    v-model="form.rangDate"
                    style="width: 280px"
                  />
                </div>
              </a-form-item>
            </div>

            <div v-if="form.type === '2'">
              <a-form-item label="自定义日期">
                <a-range-picker v-model="form.rangDate" />
              </a-form-item>
            </div>

            <!-- <div v-if="form.type === '2'">
              <a-form-item label="周期">
                <WeekPicker v-model="form.work" />
              </a-form-item>
            </div> -->
            <div v-if="form.type === '3'">
              <a-form-item label="周期">
                <WeekPicker v-model="form.work" />
              </a-form-item>
            </div>
          </div>
        </FormCard>

        <FormCard title="变动字段">
          <template #extra>
            <a-button @click="addALine">新增一行</a-button>
          </template>
          <!-- 动态新增组件 -->
          <div class="overflow" v-if="form.fields.length > 0">
            <template v-for="(post, index) of form.fields" :key="index">
              <a-form-item :label="post.label">
                <div class="flex gc-8 align-center">
                  <a-select
                    @dropdown-reach-bottom="handleScroll"
                    v-model="post.label"
                    :options="filedList"
                    style="width: 120px"
                  >
                  </a-select>
                  <a-slider
                    v-model="post.value"
                    style="width: 100px"
                    :format-tooltip="formatter"
                    :step="0.1"
                    :max="2"
                    :min="0"
                  ></a-slider>
                  <!-- <a-input-number mode="button" >
                    <template #suffix> % </template>
                  </a-input-number> -->
                  <a-button @click="handleDelete(index)"> 删除 </a-button>
                </div>
              </a-form-item>
            </template>
          </div>
          <div v-else>
            <a-empty></a-empty>
          </div>
        </FormCard>
      </a-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { listField } from "@/api/service/field/field";
import { onMounted, ref } from "vue";
import FormCard from "../components/FormCard.vue";
import { planOptions, form } from "../index";
import WeekPicker from "../components/WeekPicker.vue";
import { SelectOptionData } from "@arco-design/web-vue";

const filedPageNum = ref(1);

const filedList = ref<SelectOptionData[]>([]);

const getFiled = () => {
  listField({ pageNum: filedPageNum.value, orderByColumn: "create_time" }).then(
    (res) => {
      res.rows.map((item) => {
        filedList.value.push({
          value: item.fieldCode,
          label: item.fieldName,
        });
      });
    }
  );
};

const formatter = (value: number) => {
  return `${Math.round(value * 100)}%`;
};
onMounted(() => {
  getFiled();
});

const addALine = () => {
  form.value.fields.push({
    label: "",
    value: 1,
  });
};
const handleScroll = () => {
  filedPageNum.value++;
  getFiled();
};
const handleSubmit = () => {
  console.log(form.value);
};
const handleDelete = (index: number) => {
  form.value.fields = form.value.fields.filter((_, i) => i !== index);
};
</script>

<style scoped lang="scss">
.overflow {
  overflow-y: scroll;
  max-height: 220px;
  overflow-x: hidden;
}
</style>
