<template>
  <div ref="market" class="flex flex-col gr-8 market">
    <a-card class="head">
      <div class="flex justify-between">
        <div class="flex gc-4 align-center">
          {{ t['模板市场'] }}
          <a-tag>
            [{{ cardList.length }}/
            <template v-if="query.total"> {{ query.total }}] </template>
          </a-tag>
        </div>
        <div class="flex gc-4">
          <a-input-search
            v-model="query.templateName"
            @search="search"
            @keydown.enter="search"
          ></a-input-search>
          <a-popover trigger="click" position="br" :title="t['分辨率']">
            <a-button type="text">
              {{ t['筛选'] }}
              <icon-down />
            </a-button>
            <template #content>
              <a-card>
                <div class="flex gc-4 resolution-list">
                  <a-button
                    v-for="item in resolutionList"
                    :key="item.label"
                    :value="item.value"
                    :type="
                      query.resolutionId === item.value
                        ? 'primary'
                        : 'secondary'
                    "
                    @click="selectResolution(item.value)"
                  >
                    {{ item.label }}
                  </a-button>
                </div>
                <a-divider />
                <a-button status="warning" @click="clearResolution">
                  {{ t['清空'] }}
                </a-button>
              </a-card>
            </template>
          </a-popover>
        </div>
      </div>
    </a-card>
    <a-card :loading="loading">
      <ul v-if="cardList.length > 0" class="list">
        <li
          v-for="item in cardList"
          :key="item.templateId"
          class="template-list"
        >
          <div class="image-box">
            <a-image :src="item.imgSrc" />
          </div>
          <div class="mt-12 flex justify-between align-center actions">
            <div class="flex gc-4 align-center">
              <div class="title">{{ item.templateName.slice(0,16) }}</div>
            </div>
            <div class="copy">
              <a-button type="primary" @click="copy(item.templateId || '')">
                {{ t['复制'] }}
              </a-button>
            </div>
          </div>

          <div class="size">
            <a-tag>{{ item.resolutionDesc }}</a-tag>
          </div>
        </li>
      </ul>
      <a-empty v-else></a-empty>
    </a-card>
    <a-modal
      v-model:visible="visiable"
      :title="t['复制模板']"
      :footer="false"
      width="400px"
    >
      <div class="my-12">
        <a-input
          v-model="newTemplate.rename"
          size="large"
          :placeholder="t['请输入模板名称']"
        ></a-input>
        <a-button
          size="large"
          type="primary"
          class="w-100 mt-12"
          :disabled="newTemplate.rename.length === 0"
          @click="submit"
        >
          {{ tc['确定'] }}
        </a-button>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
  import { queryResolution } from '@/api/service/device/device';
  import { IResolution } from '@/api/service/resolution/resolution';
  import { copyTemplate, listMarket } from '@/api/service/template/template';
  import { ITemplate } from '@/api/service/template/types';
  import translate from '@/hook/useTranslate';
  import { IQueryParams } from '@/interface/http/IAxios';
  import { Message, SelectOptionData } from '@arco-design/web-vue';
  import { ref, onMounted } from 'vue';

  const t = translate('模板市场');
  const tc = translate('公共模块');

  const loading = ref(true);

  const visiable = ref(false);

  const newTemplate = ref({
    copyList: [''],
    rename: '',
  });
  const market = ref();
  const query = ref<Required<IQueryParams>>({
    pageSize: 30,
    pageNum: 1,
    templateName: '',
    resolutionId: '',
    total: 0,
    isAsc: 'desc',
    orderByColumn: 'create_time',
  });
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
    const { rows, total } = await listMarket({
      ...query.value,
    });
    loading.value = false;
    rows.forEach((e: ITemplate) => {
      cardList.value.push(e);
    });
    query.value.total = total;
  };

  const search = () => {
    cardList.value = [];
    getList();
  };
  /* 选择尺寸 */
  const selectResolution = (value: string | any) => {
    query.value.resolutionId = value;
    cardList.value = [];
    getList();
  };
  const clearResolution = () => {
    query.value.resolutionId = '';
    cardList.value = [];
    getList();
  };
  
  const scroll = () => {
    const marketEl = market.value as HTMLElement;
    marketEl.onscroll = () => {
      if (
        marketEl.scrollTop + marketEl.clientHeight ===
        marketEl.scrollHeight
      ) {
        const maxPageNum = query.value.total / cardList.value.length;
        if (query.value.pageNum >= maxPageNum) {
          Message.warning(t.value['没有更多了']);
          return;
        }
        query.value.pageNum += 1;
        getList();
      }
    };
  };

  onMounted(async () => {
    await getList();
    getResolution();
    scroll();
  });

  const submit = async () => {
    const { code, msg } = await copyTemplate(newTemplate.value);
    if (code === 200) {
      Message.success(msg);
      visiable.value = false;
      newTemplate.value.rename = '';
    } else {
      Message.warning(msg);
    }
  };
  const copy = (id: string) => {
    visiable.value = true;
    newTemplate.value.copyList = [id];
  };
</script>

<style lang="scss" scoped>
  @import './style';
</style>
