<template>
  <div class="status-list flex align-center flex-col justify-around">
    <div>
      <div class="mb-2">
        <x-icon icon="list"></x-icon>
        <span class="text-999 ml-2">更新列表</span>
      </div>
      <div class="card-list">
        <div class="status-card mb-4 p-4 flex justify-between" v-for="item in 3">
          <div class="flex align-center">
            <div class="dot dot-green mr-2"></div>
            <span>已过期</span>
          </div>
          <div class="text-bold">123456</div>
        </div>
      </div>
    </div>
    <div>
      <div class="mb-2">
        <x-icon icon="list"></x-icon>
        <span class="text-999 ml-2">价签状态</span>
      </div>
      <div class="card-list">
        <div class="status-card mb-4 p-4 flex justify-between" v-for="item in 2">
          <div class="flex align-center">
            <div class="dot dot-green mr-2"></div>
            <span>已过期</span>
          </div>
          <div class="text-bold">123456</div>
        </div>
      </div>
    </div>
    <div>
      <div class="mb-2">
        <x-icon icon="list"></x-icon>
        <span class="text-999 ml-2">基站状态</span>
      </div>
      <div class="card-list">
        <div class="status-card mb-4 p-4 flex justify-between" v-for="item in 2">
          <div class="flex align-center">
            <div class="dot dot-green mr-2"></div>
            <span>已过期</span>
          </div>
          <div class="text-bold">123456</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
.status-list {
  width: 300px;
  background-color: #f9f8f9;
  border-radius: $radius-lg;
  padding: 8px 0;
  .card-list {
    background-color: white;
    padding: 16px;
    .dot {
      width: 16px;
      height: 16px;
      border-radius: 50%;
    }
    .dot-green {
      background-color: $green;
    }
    .dot-gray {
      background-color: gray;
    }
    .dot-pink {
      background-color: $pink;
    }
  }
  .status-card {
    width: 250px;
    border-radius: 12px;
    border: 1px solid #eee;
  }
}
</style>
