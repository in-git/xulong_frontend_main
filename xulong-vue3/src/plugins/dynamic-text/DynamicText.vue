<template>
  <x-drag
    class="dynamic-text"
    title="动态字段"
    v-if="dynamicTextConfig"
    @onClose="dynamicTextConfig = false"
  >
    <x-tab v-model:index="tab" :data="tabbar" class="px-2">
      <div data-tab="1">
        <div class="p-2">
          <div class="text-999 mb-2">
            <x-icon name="list"></x-icon>
            <span>商品字段列表</span>
          </div>
          <ul class="filed-list gc-2 gr-2">
            <li v-for="item in filedList" @click="createText(item)">
              <div class="text-button cursor-pointer text-12">
                {{ item.fieldName }}
              </div>
            </li>
          </ul>
        </div>
      </div>
      <div data-tab="2">动态图片</div>
    </x-tab>
  </x-drag>
</template>

<script setup lang="ts">
import { listField } from "@/api/service/goods";
import { createDynamicText } from "@/store/events/shape.create";
import { onMounted, ref } from "vue";
import { dynamicTextConfig } from ".";
const tab = ref(0);
const tabbar = ref([
  {
    title: "动态文字",
  },
  {
    title: "动态图片",
  },
]);
const filedList = ref([] as Array<any>);
onMounted(async () => {
  var fields = await listField();
  console.log(fields);
  if (fields.code === 200) {
    filedList.value = fields.rows;
  }
});

/**
 * todo: 创建动态字段
 *
 * */
const createText = (item: any) => {
  console.log(item);
  createDynamicText(`+${item.fieldName}+`);
};
</script>

<style lang="scss" scoped>
.dynamic-text {
  width: 300px;
  height: 400px;
  background-color: white;
  right: 20%;
  top: 40%;
  .text-button {
    border: 1px solid #eee;
  }
  ul.filed-list {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(80px, 1fr));
    li {
      text-align: center;
      line-height: $item-height;
      white-space: nowrap;
    }
  }
}
</style>
