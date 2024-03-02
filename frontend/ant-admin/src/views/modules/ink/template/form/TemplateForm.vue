<template>
  <div class="system-form">
    <a-space class="w-100" direction="vertical">
      <a-card>
        <h1 class="text-bold text-24">
          Edit
          <a-tag class="text-16">{{ templateForm.templateName }}</a-tag>
        </h1>
      </a-card>

      <a-form :model="templateForm" layout="vertical">
        <a-card>
          <a-flex vertical :gap="12">
            <a-card>
              <a-form-item label="Template name" required name="templateName">
                <a-input
                  style="width: 200px"
                  placeholder="Please input template name"
                  v-model:value="templateForm.templateName"
                ></a-input>
              </a-form-item>
            </a-card>
            <a-card>
              <a-form-item label="Mode" required>
                <a-radio-group button-style="solid" v-model:value="templateForm.major">
                  <a-radio-button :value="item.value" v-for="item in modeOptions" :key="item.value">
                    {{ item.label }}
                  </a-radio-button>
                </a-radio-group>
              </a-form-item>
            </a-card>
            <a-card>
              <a-form-item label="Share" required name="share">
                <a-radio-group button-style="solid" v-model:value="templateForm.share">
                  <a-radio-button :value="item.value" v-for="item in isOption" :key="item.value">
                    {{ item.label }}
                  </a-radio-button>
                </a-radio-group>
              </a-form-item>
            </a-card>
            <a-card>
              <a-form-item label="Resolution" name="resolutionDesc" :label-col="{ span: 4 }">
                <a-tag>{{ templateForm.resolutionDesc || 'Null' }}</a-tag>
              </a-form-item>
            </a-card>
          </a-flex>
        </a-card>
        <div class="text-center form-save">
          <a-button size="middle" html-type="submit" type="primary">
            Save
            <template #icon>
              <SaveOutlined></SaveOutlined>
            </template>
          </a-button>
        </div>
      </a-form>
    </a-space>
  </div>
</template>

<script setup lang="ts">
import { isOption } from '@/data/options/system';
import { SaveOutlined } from '@ant-design/icons-vue';
import { modeOptions, templateForm } from './data';
</script>

<style lang="scss" scoped>
::v-deep(.ant-form-item) {
  margin-bottom: 0;
}
</style>
