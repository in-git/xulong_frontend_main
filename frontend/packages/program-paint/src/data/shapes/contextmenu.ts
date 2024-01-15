import {
  moveToTop,
  moveToBottom,
  moveUp,
  moveDown,
  deleteShapeById,
} from '@/store/events/shape.actions';
import { currentShape } from '@/data/bus/shapes';
import { ref } from 'vue';
import translate from '@/hook/useTranslate';

const t = translate('模板模块');
/* 组件的菜单 */
// eslint-disable-next-line import/prefer-default-export
export const shapeContextmenu = ref([
  {
    title: t.value['置顶'],
    exec: () => {
      moveToTop(currentShape.value.z);
    },
    icon: 'arrow-up-square',
  },
  {
    title: t.value['置底'],
    exec: () => {
      moveToBottom(currentShape.value.z);
    },
    icon: 'arrow-down-square',
  },
  {
    title: t.value['上移一层'],
    exec: () => {
      moveUp(currentShape.value.z);
    },
    icon: 'arrow-bar-up',
  },
  {
    title: t.value['下移一层'],
    exec: () => {
      moveDown(currentShape.value.z);
    },
    icon: 'arrow-bar-down',
  },
  {
    title: t.value['删除'],
    exec: () => {
      deleteShapeById(currentShape.value.id);
    },
    icon: 'trash',
  },
]);
