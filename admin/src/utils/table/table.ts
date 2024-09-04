import { getFormMessage } from '@/global/data/dict';
import type { FormColumn } from '@/types/form.message';
import type { ColumnProps } from '@/types/system';
import { selectionKeys } from '@/views/selector/selection/data';
import { message, type ItemType } from 'ant-design-vue';
import { compareDateStrings } from '../common/utils';
import { base64ToText } from '../file/format';

/**
 * @description: 统一请求反馈,响应后端返回的消息
 * @param {function} request API请求
 * @param {array} arg 参数列表
 */
export const response = async (request: (...arg: any) => any, ...arg: any) => {
  try {
    const { data } = await request(...arg);
    if (!data) {
      return;
    }
    if (data.code === 200) {
      message.success(data.msg);
    } else {
      message.warning(data.msg);
    }
  } catch (error) {
    // error
  }
};

/**
 * @description: 格式化表头，多处复用
 * @param {ColumnProps} data 表头
 * @param {*} operationSlot 是否有操作选项
 */
export const formatColumns = (data: ColumnProps[], operationSlot: boolean = true) => {
  let operation: ColumnProps = {
    title: '操作',
    dataIndex: 'operation',
    key: 'operation',
    fixed: 'right',
    show: true,
  };

  if (data.findIndex(e => e.dataIndex === operation.key) <= -1 && operationSlot) {
    data.push(operation);
  }

  return data.filter(e => {
    if (typeof e.show === 'undefined') {
      e.show = true;
    } else if (e.dataIndex === 'createTime' || e.dataIndex === 'updateTime') {
      /* 处理自带的两个时间字段排序 */
      e.sorter = {
        compare: (a: any, b: any) => compareDateStrings(a.createTime, b.createTime),
      };
    }
    if (!e.show) return;

    e.align = 'center';
    e.ellipsis = true;
    e.key = `${e.dataIndex}`;
    return e;
  });
};

/* 字典数据转下拉框数据 */
export const dictDataToOptions = (dict: SystemDictData[]) => {
  return dict.map(e => {
    return {
      label: e.dictLabel,
      value: e.dictValue,
      key: e.dictValue,
    };
  });
};
/* 加载动态描述信息，变量缓存，只会执行一次 */
export const loadFormMessage = async (moduleNam: string): Promise<FormColumn[]> => {
  const data = await getFormMessage(moduleNam);
  let result: FormColumn[] = [];
  if (!data.columns) return [];
  try {
    if (typeof data.columns !== 'string') {
      result = data.columns.map(e => {
        if (e.message) {
          e.message = base64ToText(e.message);
        }
        return e;
      });
    }
  } catch (error) {
    // error
  }
  return result;
};

/* 词典转菜单 */
export const dictToMenuItems = (dict: SystemDictData[]): ItemType[] => {
  return dict.map(e => {
    return {
      label: e.dictLabel,
      title: e.dictLabel,
      key: e.dictValue,
    };
  });
};
/**
 * @description:
 * 把框选的值传递给表格
 * 注意ID的字符串类型和数字类型
 * @param {Ref} keys 已选中的元素
 */
export const transferredSetValues = (keys: (string | number)[]) => {
  watch(
    selectionKeys,
    () => {
      keys = Array.from(selectionKeys.value).map(e => Number(e));
    },
    {
      deep: true,
      immediate: true,
    },
  );
};
