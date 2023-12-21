import { Tag } from '@/api/service/priceTag/types';
import { ref } from 'vue';

export const form = ref<Partial<Tag>>({
  tagId: '',
  tagCode: '',
  goodsId: '',
  templateId: '',
  mac: '',
  resolutionId: '',
  stationId: '',
  tagColor: '',
  bindMode: '1',
  bindingTime: '',
  lastUpdateTime: '',
  lastOnlineTime: '',
  status: '',
  rssi: 0,
  refreshTimes: 0,
  imgSrc: '',
  soc: 0,
  centigrade: 0,
  power: 0,
  rate: 0,
  fwVersion: '',
  deptId: '',
  stationName: '',
  stationNum: '',
  goodsName: '',
  templateName: '',
  resolutionDesc: '',
  resolutionWidth: 0,
  resolutionHeight: 0,
  alias: "a",
  goodsList:[]
});

type KV = {
  label: string,
  value: string
}
export const goodsList = ref<KV[]>([
  {
    label: "a",
    value: ""
  },
])
export const selectedKeys = ref<string[]>()
export const showDispatch = ref(false);
