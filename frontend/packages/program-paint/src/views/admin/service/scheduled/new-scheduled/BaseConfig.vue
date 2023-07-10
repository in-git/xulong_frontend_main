<template>
  <div>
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
                size="small"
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

          <div style="height: 96px; background-color: #f8f8f8" class="py-12">
            <div v-if="form.type === '1' || form.type === '4'">
              <a-form-item label="开始时间">
                <a-time-picker
                  type="time-range"
                  style="width: 194px"
                  v-model="form.rangeTime"
                />
              </a-form-item>
            </div>

            <div v-if="form.type === '2'">
              <a-form-item label="开始-结束">
                <a-range-picker v-model="form.rangDate" />
              </a-form-item>
            </div>

            <div v-if="form.type === '3'">
              <a-form-item label="周期">
                <a-range-picker v-model="form.rangDate" />
              </a-form-item>
            </div>
          </div>
        </FormCard>

        <FormCard title="变动字段">
          <template #extra>
            <a-button @click="addALine">新增一行</a-button>
          </template>
          <!-- 动态新增组件 -->
          <div class="overflow">
            <template v-for="(post, index) of form.posts" :key="index">
              <a-form-item :field="post.key">
                <div class="flex gc-4">
                  <a-select
                    style="width: 180px"
                    v-model="post.key"
                    @dropdown-reach-bottom="handleScroll"
                    :options="filedList"
                    @change="selectItem"
                  >
                  </a-select>
                  <a-input v-model="post.value" />
                  <a-button @click="handleDelete(index)"> 删除 </a-button>
                </div>
              </a-form-item>
            </template>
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

const filedPageNum = ref(1);

const filedList = ref<any[]>([]);

/**
 * todo:
 *
 * */
const getFiled = () => {
  listField({ pageNum: filedPageNum.value }).then((res) => {
    res.rows.map((item) => {
      filedList.value.push({
        value: item.fieldCode,
        label: item.fieldName,
        key: item.fieldCode,
        id: item.fieldId,
      });
    });
  });
};
onMounted(() => {
  getFiled();
});

/**
 * todo:
 *
 * */
const selectItem = (value: any) => {
  console.log(form.value.posts);
};
const addALine = () => {
  form.value.posts.push({
    label: "",
    value: "",
    key: "",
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
  form.value.posts = form.value.posts.filter((_, i) => i !== index);
};
</script>

<style scoped lang="scss">
.overflow {
  overflow-y: scroll;
  max-height: 220px;
}
</style>
