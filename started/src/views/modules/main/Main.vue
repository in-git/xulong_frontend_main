<template>
  <div class="flex gap-4 h-full p-12 w-[70%] mx-auto">
    <a-card class="w-[300px]" title="项目列表">
      <ul>
        <li>旭龙项目v1.0</li>
        <li>旭龙项目pro</li>
      </ul>
    </a-card>
    <a-card class="flex-1">
      <a-card title="项目参数配置">
        <a-form :label-col="{ span: 3 }" label-align="left" :model="form">
          <a-form-item label="项目位置">
            <a-input v-model:value="form.filePosition" class="w-fit" allow-clear></a-input>
          </a-form-item>
          <a-form-item label="端口号">
            <a-input-number v-model:value="form.port" class="w-fit" allow-clear></a-input-number>
          </a-form-item>
          <a-form-item label="服务器">
            <a-radio-group
              v-model:value="form.server"
              :options="serverOptions"
              class="w-fit"
              button-style="solid"
              option-type="button"
              allow-clear
            ></a-radio-group>
          </a-form-item>
          <a-form-item label="语言">
            <a-radio-group
              button-style="solid"
              option-type="button"
              v-model:value="form.lang"
              :options="langOptions"
              class="w-fit"
              allow-clear
            ></a-radio-group>
          </a-form-item>
          <a-form-item label="环境">
            <a-radio-group
              button-style="solid"
              option-type="button"
              v-model:value="form.mode"
              :options="modeOptions"
              class="w-fit"
              allow-clear
            ></a-radio-group>
          </a-form-item>
        </a-form>
        <ADivider />
        <div class="actions flex gap-12 items-center">
          <div class="custom-button bg-green-400 border-green-500">启动</div>
          <a-button type="ghost" class="n bg-yellow-400 border-yellow-500">重启</a-button>
          <a-button type="ghost" class="bg-blue-400 border-blue-500">打包</a-button>
          <a-button type="ghost" class="bg-red-400 border-red-500">停止</a-button>
        </div>
      </a-card>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { serverOptions, langOptions, modeOptions } from './options';
import { form } from './data';
</script>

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
  border-style: solid;
  border-width: 2px;
}
</style>
