import { queryModel } from "../service/model/model";

/* 通用请求 */
export const queryApi = {
  queryModel: async (mode: "labelValue" | "raw") => {
    const { data } = await queryModel();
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
