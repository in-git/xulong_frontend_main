<template>
  <div id="service">
    <div class="px-16 mt-4 mb-2 text-bold">
      <x-icon size="14px" class="mr-2" name="diamond"></x-icon> 场景配置
    </div>
    <x-list-item class="px-16">
      <div class="x-input flex justify-between">
        <div class="text-999 text-nowrap text-12">选择时间</div>
        <input type="time" v-model="time" @input="setTime" />
      </div>
      <div class="x-input flex justify-between">
        <div class="text-999 text-nowrap text-12">选择日期</div>
        <input type="date" v-model="date" @input="setDate" />
      </div>
    </x-list-item>
  </div>
</template>

<script setup lang="ts">
import { updateShape } from "@/store/events/shape.actions";
import { currentShape } from "@/data/bus/shapes";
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
