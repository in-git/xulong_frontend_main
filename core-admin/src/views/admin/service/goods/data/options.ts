import { setGoodsIsPrivate, setGoodsIsPrivateBatch } from "@/api/service/goods/goods";
import translate from "@/hook/useTranslate";
import { IResponse } from "@/interface/http/IAxios";
import { Message } from "@arco-design/web-vue";
import { selectedKeys } from "./table";

const t = translate("商品信息");

const getResult = (result: IResponse<any>) => {
  if (result.code === 200) {
    Message.success(result.msg);
  }
};
// eslint-disable-next-line import/prefer-default-export
export const shareOptions = [
  {
    title: t.value["所有商品公开"],
    async action() {
      const result = await setGoodsIsPrivate(1);
      getResult(result);
    }
  },
  {
    title: t.value["所有商品私有"],
    async action() {
      const result = await setGoodsIsPrivate(0);
      getResult(result);
    }
  },
  {
    title: t.value["选中商品公开"],
    async action() {
      const result = await setGoodsIsPrivateBatch(1, selectedKeys.value);
      getResult(result);
    }
  },
  {
    title: t.value["选中商品私有"],
    async action() {
      const result = await setGoodsIsPrivateBatch(0, selectedKeys.value);
      getResult(result);
    }
  }
];
