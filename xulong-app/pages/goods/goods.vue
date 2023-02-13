<template>
  <x-container title="商品管理">
    <div class="goods-list mt-4">
      <ul>
        <li v-for="item in list">
          <div class="goods-header flex justify-between">
            <span class="text-bold text-16"> {{ item.goodsName }}</span>
            <div class="flex gc-2">
              <div class="goods-button" @click="goto('goods-light', item)">
                闪灯
              </div>
              <div
                class="goods-button btn-light"
                @click="goto('goods-price', item)"
              >
                改价
              </div>
            </div>
          </div>

          <div class="flex">
            <div class="flex-1 flex flex-col gr-2">
              <div class="info-list flex">
                <div class="text-999">会员价</div>
                <div>
                  <span class="price" v-if="item.memberPrice">{{
                    item.memberPrice
                  }}</span>
                  <span v-if="item.memberPrice">￥</span>
                  <span v-else class="text-999">暂无信息</span>
                </div>
              </div>
              <div class="info-list flex text-999">
                <div class="text-999">零售价</div>
                <div>
                  <span class="price">{{ item.retailPrice }}</span>
                  <span>￥</span>
                </div>
              </div>
              <div class="info-list flex">
                <div class="text-999">促销价</div>
                <div>
                  <span class="price">{{ item.salePrice }}</span>
                  <span>￥</span>
                </div>
              </div>
            </div>
            <div v-if="!!item.goodsPhoto">图片</div>
          </div>
        </li>
      </ul>
    </div>
  </x-container>
</template>

<script>
import { goodsList } from "../../http/api";
export default {
  data() {
    return {
      list: [],
    };
  },
  mounted() {
    this.getGoodsList();
  },
  methods: {
    goto(path, goodsInfo) {
      uni.navigateTo({
        url:
          "/pages/" +
          path +
          "/" +
          path +
          "?data=" +
          encodeURIComponent(JSON.stringify(goodsInfo)),
      });
    },
    getGoodsList() {
      goodsList({
        pageSize: 100,
      }).then((res) => {
        console.log(res.rows);
        this.list = res.rows;
      });
    },
  },
};
</script>

<style lang="scss" scoped>
.goods-list {
  li {
    background-color: white;
    border-radius: 10px;
    padding: 8px 16px;
    margin-bottom: 8px;
    box-shadow: 0 2px 5px #c5c5c531;
  }
  .goods-header {
    line-height: 36px;
    margin-bottom: 12px;
    border-bottom: 1px solid #eee;
  }
  .info-list {
    line-height: 24px;

    justify-content: space-between;
    & div:first-child {
      width: 100px;
    }
    & div:last-child {
		text-align: right;
    }
  }
  .goods-button {
    background-color: #eee;
    display: inline-block;
    height: 24px;
    line-height: 24px;
    padding: 0 12px;
    border-radius: 4px;
  }
  .btn-light {
    background-color: #00a3e4;
    color: white;
  }
  .price {
    display: inline-block;
    width: 40px;
    color: #333;
  }
}
</style>
