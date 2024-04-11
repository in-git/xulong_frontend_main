// eslint-disable-next-line import/prefer-default-export
export const reviewStatusList = [
  {
    title: "生效中",
    color: "green",
    status: "0"
  },
  {
    title: "审核中",
    color: "orange ",
    status: "1"
  },
  {
    title: "驳回",
    color: "red",
    status: "2"
  }
];
export const reviewOptions = reviewStatusList.map((e) => {
  return {
    label: e.title,
    value: e.status
  };
});
