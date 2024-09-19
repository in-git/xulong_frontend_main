<template>
  <div class="flex gap-12 h-full p-12">
    <a-card class="w-[400px]" title="项目列表">
      <ul>
        <li>旭龙项目v1.0</li>
        <li>旭龙项目pro</li>
      </ul>
    </a-card>
    <a-card class="flex-1">
      <a-card title="项目参数配置">
        <a-form :label-col="{ span: 3 }" label-align="left">
          <a-form-item label="端口号">
            <a-input class="w-fit" allow-clear></a-input>
          </a-form-item>
          <a-form-item label="后端地址">
            <a-select class="w-fit" allow-clear></a-select>
          </a-form-item>
          <a-form-item label="语言">
            <a-select class="w-fit" allow-clear></a-select>
          </a-form-item>
        </a-form>
      </a-card>

      <a-card title="操作" class="mt-4">
        <div class="actions flex gap-12">
          <div class="custom-button bg-green-600">启动</div>
          <div class="custom-button bg-yellow-600">重启</div>
          <div class="custom-button bg-blue-600">打包</div>
        </div>
      </a-card>
    </a-card>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
$wh: 64px;
.custom-button {
  width: $wh;
  height: $wh;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  color: white;
  cursor: pointer;
}
</style>
