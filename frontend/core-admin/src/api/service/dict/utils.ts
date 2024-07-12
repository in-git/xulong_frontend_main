import { DICT_ENUM } from "@/enum/dict.enum";
import { getDict } from "./data/dict.data";

// eslint-disable-next-line import/prefer-default-export
export const getDictList = async (type: DICT_ENUM) => {
  const data = await getDict(type);
  console.log(data.data);

  return data.data;
};
