import { IResponse } from "@/interface/http/IAxios";
import { Message } from "@arco-design/web-vue";

export const generateColumns = (columns: Array<any>) => {
  return columns.map((item) => {
    return {
      fixed: true,
      ellipsis: true,
      tooltip: true,
      align: "center",
      width: 100,
      slotName: item.dataIndex,
      ...item,
    };
  });
};
export const resetForm = (form: any) => {
  console.log(form);

  for (const key in form) {
    if (typeof form[key] === "string") {
      form[key] = "";
    }
    if (typeof form[key] === "number") {
      form[key] = 0;
    }
    if (typeof form[key] === "boolean") {
      form[key] = false;
    } else {
      form[key] = null;
    }
  }
};
/*
form:用于重置表单
*/
export const getResult = (res: IResponse<string>, list: any, form: any) => {
  if (res.code === 200) {
    Message.success(res.msg);

    !!list && list();
    resetForm(form);
  } else {
    Message.warning(res.msg);
  }
};
