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
