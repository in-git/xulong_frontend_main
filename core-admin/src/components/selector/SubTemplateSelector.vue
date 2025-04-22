<template>
  <div>
    <div class="flex justify-between mb-2">
      <div>字段</div>
      <div>模板</div>
      <div>闪灯次数</div>
      <div>闪灯颜色</div>
      <div></div>
    </div>

    <div class="flex gap-2 flex-col">
      <div v-for="(item, key) in list" :key="key" class="flex gap-2 justify-between w-full">
        <a-select
          allow-clear
          v-model="item.param"
          :placeholder="t['选择字段']"
          style="width: 160px"
        >
          <a-option v-for="(m, key) in paramOptions" :key="key" :value="m.value">
            {{ ts[m.label] || m.label }}
          </a-option>
        </a-select>
        <a-select
          v-model="item.template"
          :placeholder="t['选择模板']"
          style="width: 160px"
          allow-clear
          :options="refTemplateOptions"
        ></a-select>
        <a-input-number
          :min="0"
          style="width: 160px"
          v-model="item.count"
          allowClear
        ></a-input-number>
        <a-select
          :options="lightColor"
          style="width: 160px"
          v-model="item.color"
          allowClear
        ></a-select>
        <a-button @click="delItem(item.id)">
          <IconDelete />
        </a-button>
      </div>
      <div>
        <a-button @click="add">{{ tc["新增"] }}</a-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { SelectOptionData } from "@arco-design/web-vue";
import { getDict } from "@/api/service/dict/data/dict.data";
import { lightColor } from "@/data/system/selection";

const ts = translate("商品信息");
const t = translate("模板模块");
const tc = translate("公共模块");
let rawObj: TemplateRefs = {
  id: "",
  count: 0,
  color: "",
  template: "",
  param: ""
  // label: "",
  // value: ""
};
const list = defineModel<TemplateRefs[]>();
const props = defineProps<{
  refTemplateOptions: SelectOptionData;
}>();
const defaultTemplateOptions = [
  {
    label: "促销价",
    value: "salePrice"
  },
  {
    label: "会员价",
    value: "memberPrice"
  },
  {
    label: "库存",
    value: "stock"
  }
];
const paramOptions = ref([...defaultTemplateOptions]);

const getDictData = async () => {
  paramOptions.value = [...defaultTemplateOptions];
  const data = await getDict("dynamic-fields");
  paramOptions.value = paramOptions.value.concat(data.data);
};
const add = () => {
  list.value?.push({
    ...rawObj
  });
};

const delItem = (id: string) => {
  list.value = list.value?.filter((item) => item.id !== id);
};
onMounted(() => {
  getDictData();
});
</script>

<style lang="scss" scoped></style>
