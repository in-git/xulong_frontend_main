<template>
  <x-drag
    class="dynamic-text"
    title="动态字段"
    v-if="dynamicTextConfig"
    @onClose="dynamicTextConfig = false"
  >
    <div class="p-2">
      <div class="text-999">
        <x-icon name="list"></x-icon>
        <span>商品字段列表</span>
      </div>
      <hr class="my-4" />
      <ul class="filed-list gc-2 gr-2">
        <li v-for="item in filedList">
          <div class="text-button cursor-pointer text-12">
            {{ item.fieldName }}
          </div>
        </li>
      </ul>
    </div>
  </x-drag>
</template>

<script setup lang="ts">
import { listField } from "@/api/service/goods";
import { onMounted, ref } from "vue";
import { dynamicTextConfig } from ".";

const filedList = ref([] as Array<any>);
onMounted(async () => {
  var fields = await listField();
  console.log(fields);
  if (fields.code === 200) {
    filedList.value = fields.rows;
  }
});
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
