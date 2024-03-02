import type { IQuery } from '@/api/config/types';
import { delTemplate, listTemplate } from '@/api/modules/ink/template/template';
import type { Template } from '@/api/modules/ink/template/types';
import type { DefaultColumn, Scope } from '@/types/management';
import { CopyFilled, DeleteOutlined, EditFilled } from '@ant-design/icons-vue';
import { useCloned } from '@vueuse/core';
import { message } from 'ant-design-vue';
import type { Key } from 'ant-design-vue/es/table/interface';
import { openTemplateForm, templateForm } from '../form/data';

type TemplateQuery = {
  scope: Scope;
  templateName: string;
};
export const templateQuery = ref<IQuery<TemplateQuery>>({
  pageNum: 1,
  total: 0,
  isAsc: 'asc',
  scope: '3',
  pageSize: 20,
  templateName: '',
});
export const templateLoading = ref(false);
export const templateKeys = ref<Key[]>([]);
export const templateData = ref<Template[]>([]);

export const loadTemplateData = async () => {
  const { data } = await listTemplate(templateQuery.value);
  templateData.value = data.rows;
  templateQuery.value.total = data.total;
};

export const delTemplates = async () => {
  const { data } = await delTemplate(templateKeys.value.map(e => e.toString()));
  message.success(data.msg);
  loadTemplateData();
};

export const templateColumns: DefaultColumn = [
  {
    title: '模板名称',
    dataIndex: 'templateName',
    key: 'templateName',
    default: true,
  },
  {
    title: '预览图',
    dataIndex: 'imgSrc',
    key: 'imgSrc',
    default: true,
  },
  {
    title: '店名',
    dataIndex: 'storeName',
    default: true,
  },
  {
    title: 'id',
    dataIndex: 'templateId',
    key: 'templateId',
    default: true,
  },
  {
    title: 'Resolution',
    dataIndex: 'resolutionDesc',
    default: true,
  },
  {
    title: '主/副',
    dataIndex: 'major',
    key: 'major',
    default: true,
  },
  {
    title: 'Share',
    dataIndex: 'share',
    default: true,
  },
  {
    title: '操作',
    dataIndex: 'optional',
    fixed: 'right',
    default: true,
    width: 100,
  },
];
export const templateDropdown = [
  {
    title: 'Copy',
    icon: markRaw(CopyFilled),
    action(item: Template) {},
  },
  {
    title: 'Edit',
    icon: markRaw(EditFilled),
    action(item: Template) {
      templateForm.value = useCloned(item).cloned.value;
      openTemplateForm();
    },
  },
  {
    title: 'Delete',
    icon: markRaw(DeleteOutlined),
    action(item: Template) {
      delTemplates();
    },
    danger: true,
  },
];
