<template>
  <div class="sidebar-asstes relative">
    <div
      class="sidebar-header flex pb-8 px-16 border-bottom align-center justify-between"
    >
      <span class="flex align-center mr-2">
        <icon-list></icon-list>
        <span class="text-12 text-999">
          {{ t['模板列表'] }}
          [
          {{ templateTabel.rows.length }}/{{ templateTabel.total }}
          ]
        </span>
      </span>
      <div class="flex">
        <!-- 搜索列表 -->
        <!-- <div v-if="!searchMode" class="flex relative gc-6">
          <a-button size="mini" shape="circle" @click="searchMode = true">
            <IconSearch />
          </a-button>

        </div> -->
        <a-button size="mini" shape="circle" @click="viewMode = !viewMode">
          <icon-mind-mapping />
        </a-button>
        <!-- <SearchTemplate @onSearch="onSearch" v-else /> -->
      </div>
    </div>
    <ul class="pl-4 mt-8 template-list">
      <li
        v-for="(item, key) in templateTabel.rows"
        :key="key"
        class="text-12 flex justify-between align-center relative flex-col"
        :class="[{ active: key === active }]"
        @click="selectItem(item)"
        @mouseenter="item.showAcions = true"
        @mouseleave="item.showAcions = false"
      >
        <div class="text-mode">
          <a-card :title="item.templateName" size="small" :bordered="false">
            <div v-if="viewMode" class="image flex flex-s">
              <img draggable="false" :src="item.imgSrc" class="w-100" />
            </div>
            <ul v-else>
              <li
                v-for="(info, key) in infoMap"
                :key="key"
                class="flex justify-between"
              >
                <div class="text-12 text-999">
                  {{ info.text }}
                </div>
                <div class="text-12 text-center" style="width: 60px">
                  {{ item[info.key] }}
                </div>
              </li>
            </ul>
          </a-card>
        </div>
      </li>
    </ul>
    <div
      v-if="templateTabel.total > templateTabel.rows.length"
      class="px-16 load-more text-999 cursor-pointer mt-8"
      @click="loadMore"
    >
      <span>{{ t['加载更多'] }}</span>
      <x-icon name="cloud-arrow-down"></x-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { listTemplate } from '@/api/service/template/template';
  import { IQueryParams, ITableResponse } from '@/interface/http/IAxios';
  import { setTemplateInfo } from '@/plugins/template-info';
  import { onMounted, ref } from 'vue';
  import { ITemplate } from '@/api/service/template/types';
  import translate from '@/hook/useTranslate';

  const t = translate('模板模块');
  const infoMap = ref([
    // {
    //   key: "templateColor",
    //   text: t.value["价签颜色"],
    //   icon: "palette",
    // },
    {
      key: 'resolutionWidth',
      text: t.value['宽度'],
      icon: 'chevron-expand',
    },
    {
      key: 'resolutionHeight',
      text: t.value['高度'],
      icon: 'arrows-angle-expand',
    },
    {
      key: 'resolutionDesc',
      text: t.value['分辨率'],
      icon: 'textarea-resize',
    },
  ]);
  const viewMode = ref(false);
  /* 模板数据 */
  const templateTabel = ref({
    rows: [] as Array<any>,
    total: 0,
    code: 200,
    msg: '',
  });
  const queryParam = ref<IQueryParams>({
    pageSize: 10,
    pageNum: 1,
    templateName: '',
  });
  /* 激活项 */
  const active = ref(-1);
  const searchMode = ref(false);
  /**
   * 注释: 加载模板
   *
   * */
  const loadTemplate = async () => {
    const result: ITableResponse<ITemplate> = await listTemplate(
      queryParam.value
    );
    if (!result.rows) return;
    result.rows.forEach((item) => {
      templateTabel.value.rows.push(item);
    });
    templateTabel.value.total = result.total;
  };
  onMounted(() => {
    loadTemplate();
  });

  /**
   * 注释: 加载更多
   *
   * */
  const loadMore = () => {
    if (!queryParam.value.pageNum) return;
    const size = Math.ceil(
      templateTabel.value.total / queryParam.value.pageNum
    );
    if (queryParam.value.pageNum <= size) {
      queryParam.value.pageNum += 1;
      loadTemplate();
    }
  };
  async function selectItem(item: any) {
    setTemplateInfo(item);
  }
</script>

<style lang="scss" scoped>
  .sidebar-asstes {
    height: calc(100vh - 100px);
    overflow-y: auto;
    line-height: initial;
    color: var(--color-text-1);
    background: var(--color-bg-3);
    width: 100%;
    transition: opacity 0.1s;

    .template-list {
      display: grid;
      column-gap: 10px;
      row-gap: 10px;
      grid-template-columns: repeat(auto-fill, minmax(170px, 1fr));
      li {
        border-radius: $radius-small;
        border: 1px solid transparent;
        width: 100%;
        color: var(--color-text-1);
        background: var(--color-bg-3);
        &:hover {
          background-color: white;
          cursor: pointer;
        }
        .image {
          height: fit-content;
          width: 100%;
          border: 1px solid transparent;
          img {
            object-fit: cover;
            width: 90%;
            height: 100%;
          }
        }
      }
    }

    .sidebar-header {
      position: sticky;
      top: 0;
      color: var(--color-text-1);
      background: var(--color-bg-3);
      z-index: 10;
      height: 32px;
      line-height: 24px;
    }

    .load-more {
      color: var(--color-text-1);
      background: var(--color-bg-3);
      text-align: center;
      padding: 8px;
    }
    /* 文本模式 */
    .text-mode {
      width: 100%;
      background-color: #f8f8f8;
      .text-detail {
        color: var(--color-text-1);
        background: var(--color-bg-3);
        padding: 4px 4px;
        border-radius: $radius-small;
        li {
          padding: 0 8px;
          line-height: 20px;
          margin-bottom: 4px;
        }
      }
    }
  }
</style>
