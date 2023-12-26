<template>
  <div>
    <a-form :model="form" auto-label-width @submit="saveOrUpdate">
      <a-form-item
        field="templateName"
        :label="t['模板名称']"
        :rules="{
          required: true,
          minLength: 2,
          maxLength: 50,
          message: tc['校验失败'],
        }"
      >
        <a-input v-model.trim="form.templateName" />
      </a-form-item>

      <a-form-item field="templateColor" :label="t['模板颜色']">
        <a-input :model-value="t[form.templateColor]" :disabled="true" />
      </a-form-item>

      <a-form-item field="mojor" :label="t['模式']">
        <a-radio-group v-model="form.major">
          <a-radio
            v-for="(item, key) in mojorList"
            :key="key"
            :value="item.value"
          >
            {{ t[item.label] }}
          </a-radio>
        </a-radio-group>
      </a-form-item>

      <a-form-item field="templateColor" :label="tc['是否共享']">
        <a-radio-group v-model="form.share" :options="isList"></a-radio-group>
      </a-form-item>

      <a-form-item
        field="name"
        :label="t['价签尺寸']"
        :disabled="!!form.templateId"
      >
        <a-select v-model="form.resolutionId">
          <a-option
            v-for="(item, key) in resolutionList"
            :key="key"
            :value="item.value"
          >
            {{ item.label }}
          </a-option>
        </a-select>
      </a-form-item>

      <a-form-item
        v-if="form.major === EMAJOR.MAIN"
        field="templateColor"
        :label="t['关联模板']"
      >
        <div class="flex gr-8 flex-col">
          <div
            v-for="(item, key) in form.templateList"
            :key="key"
            class="flex gc-8 justify-between w-100"
          >
            <a-select
              v-model="item.param"
              :placeholder="t['选择字段']"
              style="width: 160px"
            >
              <template v-for="(item, key) in paramOptions" :key="key">
                <a-option :value="item.value">{{ ts[item.label] }}</a-option>
              </template>
            </a-select>
            <a-select
              v-model="item.template"
              :placeholder="t['选择模板']"
              style="width: 160px"
              :options="refTemplateOptions"
            ></a-select>
            <a-button @click="form.templateList[key].template = ''">{{
              tc['取消']
            }}</a-button>
          </div>
        </div>
      </a-form-item>

      <a-form-item>
        <a-button type="primary" html-type="submit">
          {{ t['保存'] }}
        </a-button>
      </a-form-item>
    </a-form>
  </div>
</template>

<script setup lang="ts">
  import translate from '@/hook/useTranslate';
  import { SelectOptionData } from '@arco-design/web-vue';
  import { ref } from 'vue';
  import { EMAJOR } from '@/api/service/template/types';
  import { updateTemplate } from '@/api/service/template/template';
  import { isList } from '@/data/system/selection';
  import { form, mojorList, paramOptions, resetForm } from './form';
  import { resolutionList } from './data';

  const t = translate('模板模块');
  const tc = translate('公共模块');
  const ts = translate('商品信息');

  const refTemplateOptions = ref<SelectOptionData[]>([]);

  /* 保存或者更新 */
  async function saveOrUpdate(val: any) {
    if (val.errors) {
      return;
    }
    const result = await updateTemplate(form.value);
    resetForm();
  }
</script>

<style lang="scss" scoped></style>
