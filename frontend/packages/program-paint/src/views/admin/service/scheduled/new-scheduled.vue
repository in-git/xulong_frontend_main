<template>
  <div class="px-16 flex gr-8 w-100">
    <a-card class="flex-1" :bordered="false" title="定时/修改计划">
      <a-form size="small" :model="form" @submit="handleSubmit">
        <a-form-item field="name" tooltip="任务名称" label="任务名">
          <a-input v-model="form.name" />
        </a-form-item>
        <a-form-item>
          <a-radio-group v-model="form.type" :options="planOptions" />
        </a-form-item>

        <div v-if="form.type === '1' || form.type === '4'">
          <a-form-item label="开始时间">
            <a-time-picker style="width: 194px" v-model="form.startTime" />
          </a-form-item>
          <a-form-item label="结束时间">
            <a-time-picker v-model="form.endTime" />
          </a-form-item>
        </div>

        <div v-if="form.type === '2'">
          <a-form-item label="开始-结束">
            <a-range-picker />
          </a-form-item>
        </div>
        <div v-if="form.type === '3'">
          <a-form-item label="周期">
            <a-week-picker />
          </a-form-item>
        </div>

        <!-- 动态新增组件 -->
        <template
          v-for="(post, index) of form.posts"
          :field="post.label"
          :key="index"
        >
          <a-form-item>
            <div class="flex gc-4">
              <a-select
                style="width: 180px"
                :options="filedList"
                v-model="post.label"
                @dropdown-reach-bottom="handleScroll"
              ></a-select>
              <a-input v-model="post.value" />
              <a-button @click="handleDelete(index)">删除 </a-button>
            </div>
          </a-form-item>
        </template>
        <a-form-item>
          <a-button @click="addALine">新增一行</a-button>
        </a-form-item>
        <a-form-item>
          <a-button html-type="submit" type="primary">添加</a-button>
        </a-form-item>
      </a-form>
    </a-card>

    <a-card title="商品" size="small" class="flex-1 mt-12" :bordered="false">
      <a-transfer class="w-100" show-search :data="data" v-model:model-value="value" >
      </a-transfer>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listField } from "@/api/service/field/field";
import { listGoods } from "@/api/service/goods/goods";
import { SelectOptionData } from "@arco-design/web-vue";
import { TransferItem } from "@arco-design/web-vue/es/transfer/interface";
import { onMounted, ref } from "vue";
import { planOptions, form } from ".";

const data = ref();
const value = ["option1", "option3", "option5"];
const filedList = ref<SelectOptionData[]>([]);
const filedPageNum = ref(1);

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
      });
    });
  });
};
/**
 * todo:
 *
 * */
const getGoods = () => {
  listGoods().then((res) => {
    data.value = res.rows.map((e) => {
      return {
        label: e.goodsName || "empty",
        value: e.goodsId,
        disabled: false,
      };
    });
    console.log(data.value);
  });
};
const addALine = () => {
  form.value.posts.push({
    label: "",
    value: "",
  });
};
const handleScroll = () => {
  console.log("到底了");

  filedPageNum.value++;
  getFiled();
};
const handleSubmit = () => {
  console.log(form.value);
};
const handleDelete = (index: number) => {
  form.value.posts = form.value.posts.filter((_, i) => i !== index);
};

onMounted(() => {
  getFiled();
  getGoods();
});
</script>

<style lang="scss" scoped>
.title {
  width: fit-content;
}
.week {
  display: flex;
  gap: 8px;
  div {
    width: fit-content;
    padding: 8px 12px;
    background-color: red;
    color: white;
  }
}
.change-title {
  background-color: red;
  color: white;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 40px;
}
</style>
