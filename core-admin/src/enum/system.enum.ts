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
  /* 全部 */
  ALL = "2",
  /* 分组 */
  GROUP = "1",
  /* 自定义选择 */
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
  THIS_SHOP = "-",
  THIS_SHOP_AND_SHARED = "0",
  DIRECT_SUB_SHOP = "1",
  THIS_AND_ALL_SUB_SHOP = "2",
  THIS_AND_ALL_SUB = "3",
  SUPER_ADMIN_SHARED = "4",
  PARENT_SHARED = "5"
}
export enum ENUM_PLATFORM {
  YI_JIE_TONG = "YI_JIE_TONG"
}
