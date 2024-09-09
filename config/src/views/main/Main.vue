<template>
  <div class="h-[100vh]">
    <a-layout>
      <a-layout-header>配置中心</a-layout-header>
      <a-layout-content>
        <a-row>
          <a-col :span="12" :offset="6">
            <a-card title="数据代理结构参数">
              <a-form>
                <a-form-item label="选择语言">
                  <a-radio-group :options="langOptions"></a-radio-group>
                </a-form-item>
              </a-form>
            </a-card>
          </a-col>
        </a-row>
      </a-layout-content>
      <a-layout-footer>Footer</a-layout-footer>
    </a-layout>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import '../init';
import { getLocalConfig, configList } from '../init';

const langOptions = [
  {
    label: '泰国',
    value: 'th',
  },
];

onMounted(async () => {
  await getLocalConfig();
  console.log(configList.value);
});
</script>

<style lang="scss" scoped>
.ant-layout-header {
  color: white;
}
</style>
