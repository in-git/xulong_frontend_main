<template>
  <view>
    <x-container title="商品改价">
      <uni-card title="基础卡片" extra="额外信息" margin="8px">
        <uni-row class="demo-uni-row">
          <uni-col :span="8">
            <view>价签图片</view>
          </uni-col>
          <uni-col :span="16">
            <view>
              <uni-row>
                <uni-col>
                  <view class="flex justify-between">
                    <view class=""> </view>
                    <view class=""> {{ formData.goodsName }} </view>
                  </view>
                </uni-col>
              </uni-row>
            </view>
          </uni-col>
        </uni-row>
      </uni-card>

      <uni-card title="商品价格" class="unicard" margin="8px">
        <uni-forms :modelValue="formData">
          <uni-forms-item label="零售价" name="name">
            <uni-easyinput
              type="text"
              v-model="formData.retailPrice"
              placeholder="零售价"
            />
          </uni-forms-item>
          <uni-forms-item label="会员价" name="name">
            <uni-easyinput
              type="text"
              v-model="formData.memberPrice"
              placeholder="会员价"
            />
          </uni-forms-item>
          <uni-forms-item label="促销价" name="name">
            <uni-easyinput
              type="text"
              v-model="formData.salePrice"
              placeholder="促销价"
            />
          </uni-forms-item>
        </uni-forms>

        <template #actions>
          <div class="text-right">
            <button size="mini" type="primary" @click="updateGoods">
              确定
            </button>
          </div>
        </template>
      </uni-card>
    </x-container>
  </view>
</template>

<script>
import { updateGoods } from "../../http/api";
export default {
  data() {
    return {
      formData: {
        // count: 0,
        // color: "red",
        // barCode: "",
        // createTime: "",
        // goodsId: "0",
        // goodsName: "",
        // goodsPhoto: null,
        // /* 会员价 */
        // memberPrice: 0,
        // qrcodeUrl: "",
        // refreshTimes: "0",
        // /* 零售价 */
        // retailPrice: 0,
        // salePrice: 0,
        // salesUnit: "",
        // tagId: null,
      },
    };
  },
  onLoad(option) {
    let data = JSON.parse(decodeURIComponent(option.data));
    console.log(data);
    this.formData = data;
  },
  methods: {
    clickLeft() {
      uni.navigateBack({
        delta: 1, //返回层数，2则上上页
      });
    },
    updateGoods() {
      console.log(this.formData);
      updateGoods(this.formData).then((res) => {
        console.log(res);
        if (res.code === 200) {
          uni.showToast({
            title: "修稿成功",
          });
        }
      });
    },
  },
};
</script>

<style lang="scss"></style>
