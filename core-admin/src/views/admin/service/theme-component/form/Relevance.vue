<template>
  <div>
    <a-form-item field="major" :label="t['模式']">
      <a-radio-group v-model="form.major">
        <a-radio v-for="(item, key) in majorList" :key="key" :value="item.value">
          {{ t[item.label] }}
        </a-radio>
      </a-radio-group>
    </a-form-item>

    <a-form-item v-if="form.major === ENUM_MAJOR.MAIN" :label="t['关联模板']">
      <a-card class="w-100">
        <div class="flex gr-8 flex-col">
          <div
            v-for="(item, key) in getFiledList()"
            :key="key"
            class="flex gc-8 justify-between w-100"
          >
            <div style="width: 120px">
              {{ tg[item.title] }}
            </div>

            <a-select
              v-model="form.templateList![key].template"
              :placeholder="t['选择模板']"
              style="width: 160px"
              :options="refTemplateOptions"
              allow-clear
            ></a-select>
          </div>
        </div>
      </a-card>
    </a-form-item>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { ENUM_MAJOR } from "@/enum/system.enum";
import { listThemeComponents } from "@/api/service/theme-coms/theme.coms";
import translate from "@/hook/useTranslate";
import { getFiledList, majorList } from "../../template/form";
import { form } from "../data/form";

const t = translate("模板模块");
const tg = translate("商品信息");
const refTemplateOptions = ref();

const getThemeList = async () => {
  const { rows } = await listThemeComponents({
    pageNum: 1,
    pageSize: 10000,
    major: "1"
  });
  refTemplateOptions.value = rows.map((e) => {
    return {
      value: e.templateId,
      label: e.templateName
    };
  });
};

onMounted(() => {
  getThemeList();
});
</script>

<style lang="scss" scoped></style>
