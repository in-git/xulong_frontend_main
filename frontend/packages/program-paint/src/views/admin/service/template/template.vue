<template>
  <div class="table-container">
    <a-card class="mb-12" :bordered="false">
      <div class="flex justify-between">
        <div class="flex gc-4">
          <a-button type="primary" @click="draw()">
            {{ t['新增'] }}
          </a-button>
          <a-button @click="getList">
            {{ tc['刷新'] }}
          </a-button>
        </div>
        <div class="flex">
          <div class="flex gc-4">
            <a-select
              v-model="query.scope"
              style="width: 160px"
              :options="scopeOptions"
              @change="getList"
            >
            </a-select>
            <a-input-search
              v-model="query.templateName"
              search-button
              :placeholder="t['请输入模板名称']"
              @keydown.enter="search"
              @search="search"
            ></a-input-search>

            <a-button status="warning" @click="resetQuery">
              {{ tc['重置'] }}
            </a-button>
          </div>
          <a-divider direction="vertical" class="h-100"></a-divider>
          <InDelete :disabled="selectedKeys.length <= 0" @ok="delSelectItems" />
        </div>
      </div>
    </a-card>

    <a-card :bordered="false">
      <a-table
        v-model:selectedKeys="selectedKeys"
        column-resizable
        page-position="bottom"
        :columns="watchColumn"
        :data="tableData"
        :loading="loading"
        :scroll="{ y: '720px', x: '100%' }"
        :row-selection="{
          type: 'checkbox',
          showCheckedAll: true,
          onlyCurrent: false,
        }"
        :bordered="false"
        size="medium"
        row-key="templateId"
        :pagination="{
          pageSize: query.pageSize,
          total: query.total,
          current: query.pageNum,
          showJumper: true,
          showPageSize: true,
          showTotal: true,
        }"
        @filter-change="filterChange"
        @page-change="pageChange"
        @page-size-change="pageSizeChange"
      >
        <template #index="{ rowIndex }">
          <span>{{ rowIndex + 1 }}</span>
        </template>
        <template #tooltip> </template>
        <template #imgSrc="{ record }">
          <a-image
            :preview="false"
            :width="100"
            :height="60"
            :src="record.imgSrc"
            fit="contain"
          />
        </template>
        <template #optional="{ record }">
          <div class="flex gc-4 w-100 align-center">
            <template v-if="record.share === '1'">
              <a-link @click="copy(record.templateId)">
                {{ t['复制'] }}
              </a-link>
              <a-divider direction="vertical" />
            </template>

            <a-link @click="draw(record)">
              {{ t['绘制'] }}
            </a-link>
            <a-divider direction="vertical" />
            <a-link @click="editTemplate(record)">
              {{ tc['编辑'] }}
            </a-link>
            <a-divider direction="vertical" />
            <InDelete @ok="delSelectItems(record.templateId)">
              <IconDelete />
            </InDelete>
          </div>
        </template>

        <template #major="{ record }">
          <a-tag v-if="`${record.major}` === EMAJOR.MAIN">{{ t['主'] }}</a-tag>
          <a-tag v-else>{{ t['副'] }}</a-tag>
        </template>

        <template #share="{ record }">
          <template v-if="Number(record.share) === 0">
            <icon-stop style="color: red" />
          </template>

          <template v-else>
            <icon-share-alt style="color: green" />
          </template>
        </template>
        <template #templateId="{ record }">
          <a-tooltip :content="record.templateId">
            <div class="flex align-center" @click="copyText(record.templateId)">
              <div>...{{ record.templateId.slice(10, 18) }} </div>
              <IconCopy></IconCopy>
            </div>
          </a-tooltip>
        </template>
      </a-table>
    </a-card>

    <a-modal
      v-model:visible="modelBox"
      draggable
      :footer="false"
      :title="t['操作']"
      width="600px"
      @close="resetForm"
    >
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
    </a-modal>

    <a-modal
      v-model:visible="newTemplate.show"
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
  import { onMounted, ref } from 'vue';
  import {
    copyTemplate,
    delTemplate,
    listTemplate,
    refOptions,
    updateTemplate,
  } from '@/api/service/template/template';
  import { Message, SelectOptionData } from '@arco-design/web-vue';
  import translate, { useTranslateTable } from '@/hook/useTranslate';
  import { EMAJOR, ITemplate } from '@/api/service/template/types';
  import { IQueryParams } from '@/interface/http/IAxios';
  import { listResolution } from '@/api/service/resolution/resolution';
  // eslint-disable-next-line import/no-cycle
  import { useRouter } from 'vue-router';
  import { isList, scopeOptions } from '@/data/system/selection';
  import { copyText } from '@/utils/utils';
  import InDelete from '../../components/InDelete.vue';
  import {
    form,
    paramOptions,
    mojorList,
    resetForm,
    getFiledList,
  } from './form';
  import { columns } from './columns';
  import { getResolution, resolutionList } from './data';

  const newTemplate = ref({
    show: false,
    rename: '',
    id: '',
  });
  const router = useRouter();
  const t = translate('模板模块');
  const tc = translate('公共模块');
  const ts = translate('商品信息');
  const loading = ref(true);
  const queryObject: IQueryParams = {
    pageSize: 20,
    pageNum: 1,
    templateName: '',
    resolutionId: '',
    total: 0,
    orderByColumn: 'template_id',
    isAsc: 'desc',
    scope: '3',
  };
  const query = ref<IQueryParams>({
    ...queryObject,
  });

  const tableData = ref();
  const modelBox = ref(false);
  const refTemplateOptions = ref<SelectOptionData[]>([]);
  const watchColumn = useTranslateTable('模板模块', columns);
  const ratioList = ref<Array<SelectOptionData>>([]);

  const getResult = (code: number, msg: string) => {
    if (code === 200) {
      Message.success(msg);
      newTemplate.value.show = false;
      newTemplate.value.id = '';
      newTemplate.value.rename = '';
    } else {
      Message.warning(msg);
    }
  };
  const getTemplateOptions = async (id: string) => {
    if (form.value.templateId) {
      const { data } = await refOptions(id);
      refTemplateOptions.value = data;
    }
  };

  const getList = () => {
    loading.value = true;
    listTemplate(query.value).then((res) => {
      query.value.total = res.total;
      loading.value = false;
      tableData.value = res.rows.map((e) => {
        e.imgSrc = `${e.imgSrc}?r=${Math.random().toFixed(6)}`;
        if (!e.templateList) {
          e.templateList = form.value.templateList;
        }
        return e;
      });
      columns.forEach((item) => {
        if (item.dataIndex === 'resolutionDesc' && item.filterable) {
          item.filterable.filter = null as any;
          // eslint-disable-next-line no-shadow
          item.filterable.filters = ratioList.value.map((item: any) => {
            return {
              text: item.label,
              value: item.value,
            };
          });
        }
      });
    });
  };
  /*  */
  function pageChange(index: number) {
    query.value.pageNum = index;
    getList();
  }
  /* 编辑模板 */
  const editTemplate = async (record: ITemplate) => {
    resetForm();
    form.value = record;
    if (!record.templateList || record.templateList.length === 0) {
      form.value.templateList = getFiledList();
    }
    /* 补充的列表 */

    form.value.templateList = form.value.templateList.concat(
      JSON.parse(
        JSON.stringify(
          new Array(3 - record.templateList.length).fill({
            param: '',
            template: '',
          })
        )
      )
    );
    await getTemplateOptions(record.templateId || '');
    getResolution();
    modelBox.value = true;
  };
  /* 已经选择的值 */
  const selectedKeys = ref([]);

  onMounted(async () => {
    /* 价签尺寸列表 */
    const result = await listResolution();

    ratioList.value = result.rows.map((item) => {
      return {
        label: item.description,
        value: item.resolutionId,
      };
    });
    ratioList.value.unshift({
      label: t.value['所有'],
      value: '',
    });
    getList();
  });

  /* 保存或者更新 */
  async function saveOrUpdate(val: any) {
    if (val.errors) {
      return;
    }
    const result = await updateTemplate(form.value);
    modelBox.value = false;
    getResult(result.code, result.msg);
    resetForm();
  }

  /* 删除选中的项目 */
  async function delSelectItems(id: string) {
    let list = [];
    if (id) {
      list = [id];
    } else {
      list = selectedKeys.value;
    }
    const result = await delTemplate(list);
    getResult(result.code, result.msg);
    resetForm();
    getList();
  }

  const draw = (item?: ITemplate) => {
    if (item) {
      router.push({
        path: '/paint',
        query: {
          id: item.templateId,
        },
      });
    } else {
      router.push({
        path: '/paint',
      });
    }
  };

  const copy = async (id: string) => {
    newTemplate.value.id = id;
    newTemplate.value.show = true;
    getList();
  };

  const submit = async () => {
    const result = await copyTemplate({
      copyList: [newTemplate.value.id],
      rename: newTemplate.value.rename,
    });
    getResult(result.code, result.msg);
    resetForm();
    getList();
    newTemplate.value.id = '';
    newTemplate.value.show = false;
  };
  const pageSizeChange = (size: number) => {
    query.value.pageSize = size;
    getList();
  };
  /**
   * 注释:重置筛选
   *
   * */
  const resetQuery = () => {
    query.value = {
      ...queryObject,
    };
    getList();
  };

  const search = () => {
    query.value.pageNum = 1;
    getList();
  };

  const filterChange = (dataIndex: string, filteredValues: string[]) => {
    if (dataIndex === 'resolutionDesc') {
      dataIndex = 'resolutionId';
    }
    query.value.pageNum = 1;
    // eslint-disable-next-line prefer-destructuring
    query.value[dataIndex] = filteredValues[0];
    getList();
  };
</script>
