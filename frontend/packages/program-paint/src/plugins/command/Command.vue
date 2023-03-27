<template>
  <div
    class="command flex flex-col"
    v-if="commandConfig.show"
    v-draggable="true"
    @click="inputFocus"
  >
    <div class="cmd-header flex justify-between px-16 align-center" data-drag>
      <div><x-icon name="command"></x-icon> <span>管理员</span></div>
      <x-icon
        @click.stop="commandConfig.show = false"
        name="x-lg"
        pointer
        bg
      ></x-icon>
    </div>
    <div class="cmd-content flex-1">
      <div v-for="item in commandConfig.content" class="text-14">
        {{ item }}
      </div>
      <div class="flex">
        <div class="flex align-center">
          <span class="text-nowrap text-14">TEMPALTE:></span>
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
import { nextTick, ref } from "vue";
import { commandConfig } from ".";

const commandInput = ref();
const command = ref("");
const prefixText = `旭龙物联:>`;
var floatFlag = -1;
const commandList = ref([] as Array<string>);
function inputFocus() {
  var dom = commandInput.value as HTMLInputElement;
  dom.focus();
}

/**
 * todo: 滑动到底部
 *
 * */
function scrollToBottom() {
  var cmdContent = document.querySelector(".cmd-content");
  cmdContent?.scrollTo({
    top: cmdContent.scrollHeight,
  });
}
/* 按下确定 */
function comfirm() {
  try {
    var res = eval(command.value);

    if (!res) {
      commandConfig.content.push(prefixText);
    } else {
      var commandText = `旭龙物联:>` + command.value;
      commandConfig.content.push(commandText);
      commandList.value.push(commandText);
      commandConfig.content.push(res);
    }
  } catch (error: any) {
    commandConfig.content.push(error);
  }
  command.value = "";
  nextTick(() => {
    scrollToBottom();
  });
}

/* 按下上下左右 */
function keydown(e: KeyboardEvent) {
  if (e.key === "ArrowUp") {
    if (floatFlag == -1) {
      floatFlag = commandList.value.length;
    }
    if (floatFlag > 0) {
      command.value = commandList.value[--floatFlag].replace(prefixText, "");
    }
  } else if (e.key === "ArrowDown") {
    if (floatFlag == -1) {
      floatFlag = 0;
    }
    if (floatFlag < commandList.value.length) {
      command.value = commandList.value[floatFlag++].replace(prefixText, "");
    }
  }
}
addEventListener("keydown", keydown);
</script>

<style lang="scss" scoped>
.command {
  position: fixed;
  width: 600px;
  height: 400px;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);

  .cmd-header {
    background-color: white;
    border: 1px solid #999;
    border-bottom: none;
    height: 32px;
    position: sticky;
    top: 0;
  }
  .cmd-content {
    overflow-y: auto;
    background-color: black;
    color: white;
    white-space: pre-wrap;
    user-select: text !important;
    input {
      color: white;
      padding: 0;
      outline: none;
      border: none;
      font-size: 14px;
    }
  }
}
</style>
