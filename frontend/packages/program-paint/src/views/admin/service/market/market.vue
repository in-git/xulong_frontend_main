<template>
  <div>
    <div class="flex flex-col gr-8">
      <a-card>
        <div class="flex justify-between">
          <div>模板市场</div>
          <div>
            <a-dropdown>
              <a-button size="mini">
                筛选
                <icon-down />
              </a-button>
              <template #content>
                <a-doption> 尺寸：4.2</a-doption>
              </template>
            </a-dropdown>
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
  import { listTemplate } from '@/api/service/template/template';
  import { ITemplate } from '@/api/service/template/types';
  import { ref, onMounted } from 'vue';

  const loading = ref(true);

  const cardList = ref<ITemplate[]>([]);
  const getList = async () => {
    const { rows } = await listTemplate({
      pageSize: 100,
    });
    loading.value = false;
    cardList.value = rows;
  };

  onMounted(() => {
    getList();
  });
</script>

<style lang="scss" scoped>
  @import './style';
</style>
