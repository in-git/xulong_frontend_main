<template>
  <x-container title="价签列表">
    <div class="px-2 mt-2">
      <ul class="price-tag gc-2 gr-2">
        <li v-for="item in data" @click="selectItem(item)">
          <div class="flex flex-col">
            <div v-if="!item.hiddenImage" class="has-image">
              <img
                :src="item.imgSrc"
                @error="item.hiddenImage = true"
                class="flex-1"
                height="84"
              />
            </div>
            <div
              class="no-image w-100 h-100 flex-1 text-999 flex justify-center relative"
              v-else
            >
              图片显示异常
            </div>
          </div>
          <div class="mt-2 px-1 border-bottom pb-1">
            <div>{{ item.tagCode }}</div>
          </div>
          <div class="text-12">
            <div class="text-999 flex justify-between mt-2 px-1">
              <span>基站编号</span>
              <span>{{ item.stationNum }}</span>
            </div>
            <div class="text-999 flex justify-between mt-2 px-1">
              <span>模板名</span>
              <span>{{ item.templateName }}</span>
            </div>
            <div class="text-999 flex justify-between mt-2 px-1 mb-1">
              <span>尺寸信息</span>
              <span>{{ item.resolutionDesc }}</span>
            </div>
          </div>
        </li>
      </ul>
    </div>
    <br />
  </x-container>
</template>

<script>
import { listPriceTag } from "../../http/api";
export default {
  data() {
    return {
      list: [],
      // 选择框
      selected: {
        isOnline: false,
        netId: 0,
        sizeId: 0,
      },
      query: {
        pageNum: 1,
        pageSize: 100,
        status: undefined,
        /* 总页数,本地计算所得 */
        totalPage: 0,
        /* 总条数 */
        total: -0,
      },
      // 扫描到的结果
      qrcode: "",
      // 网关区域
      netArea: [
        {
          value: 1,
          text: "篮球",
        },
        {
          value: 2,
          text: "足球",
        },
        {
          value: 3,
          text: "游泳",
        },
      ],
      onLineOption: [
        {
          value: 1,
          text: "在线",
        },
        {
          value: 2,
          text: "离线",
        },
      ],
      sizeOptions: [
        {
          value: 1,
          text: "600*630",
        },
        {
          value: 2,
          text: "620*150",
        },
      ],
    };
  },
  onLoad() {
    listPriceTag(this.query).then((res) => {
      console.log(res);
      this.list = res.rows;
    });
  },
  methods: {
    selectItem(item) {
      uni.$emit("device", item);
      uni.navigateTo({
        url: "/pages/device/device?id=" + item.tagId,
      });
    },
  },
  computed: {
    data() {
      return this.list.map((item, key) => {
        item.hiddenImage = false;
        if (!item.key) {
          item[key] = "暂无数据";
        }
        return item;
      });
    },
  },
};
</script>

<style lang="scss" scoped>
%after {
  &::after {
    content: "";
    position: absolute;
    bottom: 0;
    height: 20px;
    background: linear-gradient(to bottom, #ffffff00, #00000027);
    left: 0;
    width: 100%;
  }
}
.price-tag {
  display: grid;
  grid-template-columns: 1fr 1fr;
  li {
    border-bottom: 1px solid #eee;
    background-color: white;
    border-radius: 6px;
    overflow: hidden;
  }
  .no-image {
    height: 84px;
    line-height: 84px;
    @extend %after;
  }
  .has-image {
    position: relative;
    @extend %after;
  }
  img {
    object-fit: fill;
  }
}
.border-bottom {
  border-bottom: 1px solid #eee;
}
</style>
