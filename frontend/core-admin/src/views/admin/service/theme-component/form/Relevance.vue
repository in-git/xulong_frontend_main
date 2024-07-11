<template>
  <div>
    <a-form-item field="major" :label="'模式'">
      <a-radio-group v-model="form.major">
        <a-radio v-for="(item, key) in majorList" :key="key" :value="item.value">
          {{ item.label }}
        </a-radio>
      </a-radio-group>
    </a-form-item>

    <a-form-item v-if="form.major === E_MAJOR.MAIN" field="templateColor" label="关联模板">
      <div class="flex gr-8 flex-col">
        <div
          v-for="(item, key) in form.templateList"
          :key="key"
          class="flex gc-8 justify-between w-100"
        >
          <a-select v-model="item.param" placeholder="选择字段" style="width: 160px">
            <template v-for="(item, key) in paramOptions" :key="key">
              <a-option :value="item.value">{{ tc[item.label] }}</a-option>
            </template>
          </a-select>

          <a-select
            v-model="item.template"
            :placeholder="'选择模板'"
            style="width: 160px"
            :options="refTemplateOptions"
          ></a-select>
          <a-button @click="form.templateList![key].template = ''">{{ tc["取消"] }}</a-button>
        </div>
      </div>
    </a-form-item>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { ref } from "vue";
import { E_MAJOR } from "@/api/service/template/types";
import { majorList, paramOptions } from "../../template/form";
import { form } from "../data/form";

const tc = translate("公共模块");
const refTemplateOptions = ref();

const getThemeList = () => {};
</script>

<style lang="scss" scoped></style>
