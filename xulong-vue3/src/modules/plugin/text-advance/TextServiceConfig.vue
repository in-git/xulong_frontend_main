<template>
  <div id="service ">
    <h2 class="px-2 mt-4 mb-2">
      <x-icon size="14px" class="mr-1" name="diamond"></x-icon> 场景配置
    </h2>
    <x-list-item class="px-4">
      <div class="x-input flex justify-between">
        <div class="text-999 text-nowrap text-12">选择时间</div>
        <input type="time" v-model="time" @input="setTime" />
      </div>
      <div class="x-input flex justify-between">
        <div class="text-999 text-nowrap text-12">选择日期</div>
        <input type="date" v-model="date" @input="setDate" />
      </div>
    </x-list-item>

    <hr />
    <x-list-item class="px-4">
      <div class="flex justify-between w-100">
        <div class="text-12 text-999 text-nowrap">金额</div>
        <div class="x-input flex justify-right">
          <input placeholder="请输入金额" class="mr-1" v-model="money" />
          <x-button form @click="setMoney('$')">$</x-button>
          <x-button form primary @click="setMoney('￥')">￥</x-button>
        </div>
      </div>
    </x-list-item>
  </div>
</template>

<script setup lang="ts">
import { updateShape } from "@/store/events/shape.actions";
import { currentShape } from "@/store/static/shapes";
import { unredo } from "@/store/undo.redo";
import { ref } from "vue";

let time = ref();
let date = ref();
let money = ref();

/**
 * todo: 设置金钱
 *
 * */

const setMoney = (flag: string) => {
  currentShape.value.text = flag + money.value;
  updateShape(currentShape.value);
};

/**
 * todo: 设置时间
 *
 * */
const setTime = () => {
  currentShape.value.text = time.value;
  unredo.save();
};

/**
 * todo: 设置日期
 *
 * */
const setDate = () => {
  currentShape.value.text = date.value;
};
</script>

<style lang="scss" scoped>
.x-input {
  width: 100%;
  border: 1px solid transparent;
  border-radius: 4px;
  input {
    width: 100px;
    border: 1px solid transparent;
    line-height: $item-height;
    &:hover,
    &:focus {
      border: 1px solid #eee;
    }
  }
}
</style>
