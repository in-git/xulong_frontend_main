<template>
  <div>
    <div class="flex flex-col gr-8">
      <a-card>
        <div class="flex justify-between">
          <div>模板市场</div>
          <div class="flex gc-4">
            <a-input-search size="mini"></a-input-search>
            <a-popover trigger="click" position="br" title=" 尺寸">
              <a-button size="mini">
                筛选
                <icon-down />
              </a-button>
              <template #content>
                <a-card>
                  <div class="flex gc-4 resolution-list">
                    <a-button
                      v-for="item in resolutionList"
                      :key="item.label"
                      :value="item.value"
                      size="mini"
                      :type="
                        resolution === item.value ? 'primary' : 'secondary'
                      "
                      @click="selectResolution(item.value)"
                    >
                      {{ item.label }}
                    </a-button>
                  </div>
                  <a-divider />
                  <a-button
                    size="mini"
                    status="warning"
                    @click="clearResolution"
                  >
                    清空
                  </a-button>
                </a-card>
              </template>
            </a-popover>
          </div>
        </div>
      </a-card>
      <a-card
        :body-style="{ 'max-height': '760px', 'overflow': 'auto' }"
        :loading="loading"
      >
        <ul class="list">
          <li
            v-for="item in cardList"
            :key="item.templateId"
            class="template-list"
          >
            <div class="image-box">
              <img :src="item.imgSrc" />
            </div>
            <div class="mt-12 flex justify-between align-center actions">
              <div class="flex gc-4 align-center">
                <div class="title">{{ item.templateName }}</div>
              </div>
              <div class="copy">
                <a-button type="primary" size="mini">复制</a-button>
              </div>
            </div>

            <div class="size">
              <a-tag>{{ item.resolutionDesc }}</a-tag>
            </div>
          </li>
        </ul>
      </a-card>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { queryResolution } from '@/api/service/device/device';
  import { IResolution } from '@/api/service/resolution/resolution';
  import { listTemplate } from '@/api/service/template/template';
  import { ITemplate } from '@/api/service/template/types';
  import { SelectOptionData } from '@arco-design/web-vue';
  import { ref, onMounted } from 'vue';

  const loading = ref(true);

  /* 当前的已选择的尺寸 */
  const resolution = ref<string>('');

  const cardList = ref<ITemplate[]>([]);
  /* 分辨率列表 */
  const resolutionList = ref<SelectOptionData[]>([]);
  const getResolution = async () => {
    const { data } = await queryResolution();
    resolutionList.value = data.map((item: IResolution) => ({
      label: item.description,
      value: item.resolutionId,
    }));
  };
  const getList = async () => {
    const { rows } = await listTemplate({
      pageSize: 100,
    });
    loading.value = false;
    cardList.value = rows;
  };
  /* 选择尺寸 */
  const selectResolution = (value: string | any) => {
    resolution.value = value;

    getList();
  };
  const clearResolution = () => {
    resolution.value = '';
    getList();
  };
  onMounted(async () => {
    await getList();
    getResolution();
  });
</script>

<style lang="scss" scoped>
  @import './style';
</style>
