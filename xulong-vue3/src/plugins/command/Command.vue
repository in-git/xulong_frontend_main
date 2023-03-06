<template>
  <div
    class="command flex flex-col"
    v-if="commandConfig.show"
    v-draggable="true"
    @click="inputFocus"
  >
    <div class="cmd-header flex justify-between px-2 align-center" data-drag>
      <div><x-icon name="command"></x-icon> <span>管理员</span></div>
      <x-icon name="x-lg" pointer bg></x-icon>
    </div>
    <div class="cmd-content flex-1">
      <div v-for="item in commandConfig.content">
        {{ item }}
      </div>
      <div class="flex">
        <div class="flex align-center">
          <span class="text-nowrap">旭龙物联:</span>
          <x-icon name="chevron-right" size="12px"></x-icon>
        </div>
        <input
          ref="commandInput"
          type="text"
          v-focus
          v-model="command"
          @keydown.enter="comfirm"
          class="w-100"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { commandConfig } from ".";

const commandInput = ref();
const command = ref("");
function inputFocus() {
  var dom = commandInput.value as HTMLInputElement;
  dom.focus();
}
function comfirm() {
  try {
    var res = eval(command.value);
    if (!res) {
      commandConfig.content.push("undefined");
    } else {
      commandConfig.content.push(res);
    }
  } catch (error: any) {
    console.log("error=", error);
    commandConfig.content.push(error);
  }
  command.value = "";
}
</script>

<style lang="scss" scoped>
.command {
  position: fixed;
  width: 600px;
  height: 300px;
  left: 10%;
  top: 30%;
  .cmd-header {
    background-color: white;
    border: 1px solid #000;
    border-bottom: none;
    height: 32px;
  }
  .cmd-content {
    background-color: black;
    color: white;
    white-space: pre-wrap;
    input {
      color: white;
    }
  }
}
</style>
