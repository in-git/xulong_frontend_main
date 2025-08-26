import { queryModel } from "../service/model/model";

/* 通用请求 */
export const queryApi = {
  queryModel: async (mode: "labelValue" | "raw", isLcd: boolean = true) => {
    const { data } = await queryModel(isLcd);
    if (mode === "labelValue") {
      return data.map((e: any) => {
        return {
          label: e.description,
          value: e.id
        };
      });
    }
    return data;
  }
};
