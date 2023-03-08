<template>
  <div class="home-page p-4 flex flex-col">
    <div class="page-header flex justify-between">
      <h3>HELLO ROBART</h3>
      <div class="flex gc-4 align-center">
        <x-icon icon="search" button></x-icon>
        <x-icon icon="house" button></x-icon>
        <a-divider type="vertical"></a-divider>
        <a-avatar></a-avatar>
      </div>
    </div>
    <a-divider class="mt-4"></a-divider>
    <div class="dashboard p-4 gc-4 flex-1 flex">
      <div class="flex-2">
        <ul class="card-continer flex gc-6 gr-6">
          <li v-for="item in 4" class="p-4 gc-4 flex align-center justify-between">
            <div class="flex align-center gc-4">
              <a-avatar></a-avatar>
              <div>
                <h4 class="text-16">213</h4>
                <div>213</div>
              </div>
            </div>
            <div>
              <x-icon icon="chevron-right"></x-icon>
            </div>
          </li>
        </ul>
        <!-- 一些其他东西 -->
        <div></div>
      </div>
      <div class="flex-1">
        <div class="info-container p-4">
          Lorem ipsum dolor, sit amet consectetur adipisicing elit. Quidem illum eaque, recusandae
          dicta laborum debitis maxime. Maiores quaerat perferendis praesentium aliquid, alias
          repellendus dolores molestias unde aliquam fugiat maxime provident!
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
.home-page {
  width: 100%;
  height: 100%;
  background-color: white;
  border: 1px solid #eee;
  border-radius: $radius-lg;
  .dashboard {
    background-color: #f9f8f9;
  }
  .card-continer {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(40%, 1fr));
    li {
      height: 78px;
      flex-wrap: wrap;
      background-color: white;
      border-radius: $radius-lg;
    }
  }
  .info-container {
    background-color: $primary;
    height: 240px;
    border-radius: $radius-lg;
  }
}
</style>
