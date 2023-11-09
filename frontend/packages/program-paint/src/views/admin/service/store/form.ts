import { IStore } from '@/api/service/store/types';
import { ref } from 'vue';

export const form = ref<IStore>({
  id: '',
  parentId: '',
  storeName: '',
  storeManager: '',
  telephone: '',
  equipmentCount: null,
  createTime: '',
  password: '',
  username: '',
  userId: '',
  storeNo: '',
});
export const showModal = ref(false);
