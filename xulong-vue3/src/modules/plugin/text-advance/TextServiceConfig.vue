<template>
  <div id="service">
    <h2 class="px-2 mt-4 mb-2">场景配置</h2>
    <x-list-item class="px-2 flex justify-between">
      <x-time-input></x-time-input>
      <x-date-input></x-date-input>
    </x-list-item>

    <hr />
    <x-list-item class="px-2">
      <div class="flex justify-between w-100">
        <div class="text-12 text-999">金额</div>
        <div>
          <x-input placeholder="请输入金额" />
          <x-button form primary>确定</x-button>
        </div>
      </div>
    </x-list-item>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped></style>
