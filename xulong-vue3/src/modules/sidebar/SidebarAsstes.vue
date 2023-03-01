<template>
  <div class="sidebar-asstes relative">
    <div class="sidebar-header flex pb-2 px-2 border-bottom align-center">
      <x-icon name="list"></x-icon>
      <span class="text-12 text-999">
        模板列表 [ {{ templateTabel.rows.length }}/{{ templateTabel.total }} ]
      </span>
    </div>
    <ul class="pl-2 mt-2 template-list">
      <li
        v-for="(item, key) in templateTabel.rows"
        class="text-12 px-2 mb-1 flex py-1 justify-between align-center relative flex-col"
        :class="[{ active: key === active }]"
        @click="selectItem(item, key)"
        @mouseenter="item.showAcions = true"
        @mouseleave="item.showAcions = false"
      >
        <div class="p-3 image flex flex-s">
          <img draggable="false" :src="item.imgSrc" class="w-100" alt="" />
        </div>
      </li>
    </ul>
    <div
      class="px-2 load-more text-999 cursor-pointer"
      v-if="templateTabel.total > templateTabel.rows.length"
      @click="loadMore"
    >
      <span>加载更多</span>
      <x-icon name="cloud-arrow-down"></x-icon>
    </div>
    <!--弹出面板 -->
    <div class="template-info" v-draggable="true" v-if="templateInfo.show">
      <div
        data-drag
        class="title px-4 py-2 text-bold text-16 border-bottom flex align-center justify-between"
      >
        <div>
          <span>{{ templateInfo.title }}</span>
          <span class="tags ml-2">{{ templateInfo.info.resolutionDesc }}</span>
        </div>
        <x-icon
          name="x-lg"
          bg
          pointer
          @click="templateInfo.show = false"
        ></x-icon>
      </div>
      <div class="px-2 image my-4 flex flex-s">
        <img draggable="false" :src="templateInfo.image" alt="" />
      </div>
      <hr />
      <div class="px-2 actions flex justify-between align-center">
        <div class="flex gc-2">
          <div class="relative">
            <div
              class="icon-item flex gc-2 cursor-pointer"
              @click="templateInfo.showDropdown = true"
            >
              <x-icon pointer name="info-circle" size="16px"></x-icon>
              <!-- 下拉信息菜单 -->
            </div>

            <ul class="dropdown" v-if="templateInfo.showDropdown">
              <li>
                <span class="text-14 text-bold">
                  {{ templateInfo.info.templateName }}
                </span>
                <div>
                  <x-icon
                    @click="templateInfo.showDropdown = false"
                    bg
                    light
                    pointer
                    name="x-lg"
                  ></x-icon>
                </div>
              </li>
              <hr />
              <li v-for="item in infoMap">
                <div class="text-eee">{{ item.text }}</div>
                <div>{{ templateInfo.info[item.key] }}</div>
              </li>
            </ul>
          </div>
        </div>

        <div>
          <x-button primary @click="editTemplate">编辑模板</x-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { listTemplate } from "@/api/service/template";
import { IQueryParams, ITableResponse } from "@/interface/IAxios";
import { onMounted, ref } from "vue";
/* 模板数据 */
const templateTabel = ref<ITableResponse>({
  rows: [] as any,
  total: 0,
  code: 200,
  msg: "",
});
const queryParam = ref<IQueryParams>({
  pageSize: 10,
  pageNum: 1,
});
/* 激活项 */
const active = ref(-1);

// 价签信息对照表
let infoMap = ref([
  {
    key: "templateColor",
    text: "价签颜色",
  },
  {
    key: "resolutionWidth",
    text: "价签宽度",
  },
  {
    key: "resolutionHeight",
    text: "价签高度",
  },
  {
    key: "resolutionDesc",
    text: "价签尺寸",
  },
]);
const templateInfo = ref({
  title: "",
  image: "",
  show: false,
  info: {} as any,
  showDropdown: false,
});
/**
 * todo: 加载模板
 *
 * */
const loadTemplate = async () => {
  var result: ITableResponse = await listTemplate(queryParam.value);
  if (!result.rows) return;
  result.rows.forEach((item) => {
    templateTabel.value.rows.push(item);
  });
  templateTabel.value.total = result.total;
};
onMounted(() => {
  loadTemplate();
});


/**
 * todo: 编辑模板
 *
 * */
const editTemplate = ()=>{
  console.log(templateInfo.value);

}
/**
 * todo: 加载更多
 *
 * */
const loadMore = () => {
  if (!queryParam.value.pageNum) return;
  var size = Math.ceil(templateTabel.value.total / queryParam.value.pageNum);
  if (queryParam.value.pageNum <= size) {
    queryParam.value.pageNum++;
    loadTemplate();
  }
};
function selectItem(item: any, key: number) {
  active.value = key;
  templateInfo.value.image = item.imgSrc;
  templateInfo.value.title = item.templateName;
  templateInfo.value.show = true;
  templateInfo.value.info = item;
}
</script>

<style lang="scss" scoped>
.sidebar-asstes {
  height: calc(100vh - 100px);
  overflow-y: auto;
  line-height: initial;
  background-color: #eee;
  width: 100%;
  transition: opacity 0.1s;

  .template-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    li {
      border-radius: $radius-small;
      border: 1px solid transparent;
      width: 100%;
      &:hover {
        background-color: #eee;
        cursor: pointer;
      }
      .image {
        background-color: white;
        height: 100px;
        width: 100%;
        border-radius: $radius-small;
        border: 1px solid transparent;
        img {
          object-fit: contain;
          height: 100%;
        }
      }
    }
    li.active {
      border: 1px solid $primary;
      background-color: $primary;
    }
  }

  .template-info {
    left: 80%;
    position: fixed;
    background-color: white;
    border: 1px solid #eee;
    box-shadow: $shadow;
    top: 120px;
    width: 400px;
    left: 24%;
    z-index: 40;
    white-space: initial;
    border-radius: $radius-small;
    .content {
      background-color: white;
    }
    .image {
      width: 100%;
      height: 180px;

      img {
        width: 80%;
        object-fit: contain;
        height: 100%;
      }
    }
  }
  .sidebar-header {
    position: sticky;
    top: 0;
    background-color: white;
    z-index: 10;
  }
  .actions {
    padding: 10px 0;
    .icon-item {
      background-color: #f8f8f8;
      padding: 4px 16px;
      border-radius: $radius-small;
    }
  }
  .tags {
    background-color: #333;
    color: white;
    border-radius: 2px;
    padding: 0 6px;
    line-height: 14px;
    font-size: 12px;
  }
  .dropdown {
    background-color: #333;
    color: white;
    position: absolute;
    top: calc(100% + 10px);
    left: 0;
    border-radius: $radius-small;
    align-items: center;
    width: 200px;
    padding: 10px;
    li {
      display: flex;
      justify-content: space-between;
      align-content: center;
      line-height: 24px;
      div {
        font-size: 12px;
      }
      & div:first-child {
        color: #aaa;
      }
    }
  }
  .load-more {
    background-color: white;
    text-align: center;
    padding: 8px;
  }
}
</style>
