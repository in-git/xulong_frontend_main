<template>
  <div data-drag class="text-bold text-16 flex justify-between">
    <div>系统导航</div>
    <div>
      <IconClose class="cursor-pointer" @click="showAddition = false" />
    </div>
  </div>
  <div class="flex flex-1 h-100 gc-12">
    <div class="flex-1 flex flex-col gr-8 left-card cursor-pointer">
      <img :src="computer" />
      <div class="desc flex-s">
        在下发前需要准备的一些数据,如商品数据,价签数据等,当你首次使用该系统,请先进入此导航
      </div>
      <div class="text-16 text-bold text-center">数据管理</div>
    </div>

    <!--  -->
    <div class="flex flex-2 gc-12 m-12 right-card p-12">
      <div class="flex-1 flex flex-col gr-8 justify-between single">
        <img :src="message" class="border-4 w-100" height="130" />
        <div class="card-desc flex-1 flex flex-col gr-12">
          <div class="desc text-12 flex-s flex">
            当你有少量数据需要下发时，可以选择这个导航,修改里面的数据,将会引起下发行为
          </div>
          <div class="text-16 text-bold text-center">单个下发</div>
        </div>
      </div>

      <div class="flex-1 flex flex-col gr-8 justify-between multiple">
        <img :src="desktop" class="w-100 border-4" height="130" />
        <div class="card-desc flex-1 flex flex-col gr-12 card-dark">
          <div class="desc flex-s">
            当你有大量数据需要下发时，可以选择这个导航,目前是通过excel的方式
          </div>
          <div class="text-16 text-bold text-center">批量下发</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import computer from "@/assets/addition/image-computer.svg";
import message from "@/assets/addition/card-message.svg";
import desktop from "@/assets/addition/desktop.svg";
import { showAddition } from "../bus";
</script>

<style lang="scss" scoped>
.desc {
  background-color: #f8f8f8;
  border-radius: 8px;
  height: 120px;
  padding: 8px 12px;
  color: #666;
  font-size: 12px;
}
%card {
  border: 1px solid transparent;
  border-radius: 8px;
  &:hover {
    cursor: pointer;
    border: 1px solid #ff9d42;
    box-shadow:0 0 10px #ff9d4277
  }
}
.left-card {
  background-color: white;
  padding: 12px;
  border-radius: 8px;
  @extend %card;
}

.right-card {
  background-color: white;
  overflow: hidden;
  border-radius: 8px;
  img {
    overflow: hidden;
    object-fit: cover;
    border-radius: 8px;
  }
  .single {
    background-color: #f2c09d6e;
    @extend %card;
  }
  .multiple {
    background-color: #4569848e;
    overflow: hidden;
    @extend %card;
  }
  .card-desc {
    border-radius: 8px;
    padding: 12px;
  }
}
[data-drag]{
    line-height: 42px;
}
</style>
