import { ref } from 'vue';

// eslint-disable-next-line import/prefer-default-export
export const formData = ref({
  show: false,
  menuId: '',
  menuName: '',
  parentName: null,
  parentId: '0',
  orderNum: undefined as any,
  path: '',
  component: '',
  isFrame: 1,
  isCache: 1,
  menuType: '目录',
  visible: '0',
  status: 0,
  perms: [],
  icon: '#',
  createBy: '',
  createTime: '',
  updateBy: null,
  updateTime: null,
  remark: '',
  params: {},
});
