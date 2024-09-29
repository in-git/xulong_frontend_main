// eslint-disable-next-line import/prefer-default-export
export enum ScheduleTypeEnum {
  /* 单次 */
  ONE_TIME = "0",
  /* 每天 */
  DAILY = "1",
  /* 自定义日期 */
  CUSTOM_DATE = "2",
  /* 星期 */
  WEEKLY = "3"
}

/* 设备类型 */
export enum DeviceTypeEnum {
  ALL = "2",
  GROUP = "1",
  CUSTOM = "0"
}

/* 主副模版 */
export enum ENUM_MAJOR {
  MAIN = "0",
  SUB = "1"
}
/**
 * @description:数据范围
 */

export enum ENUM_DATA_SCOPE {
  THIS_SHOP = "0",
  SUB_SHOP = "1",
  THIS_AND_SUB_SHOP = "2",
  ALL = "3",
  /* 公共素材 */
  SELF = "4",
  COMMON = "5"
}
