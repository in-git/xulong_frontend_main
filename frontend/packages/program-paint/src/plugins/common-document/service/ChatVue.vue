<template>
  <div class="chat-room h-100 flex flex-col gr-2">
    <div
      class="text-bold flex justify-between align-center chat-title py-4 px-16"
    >
      <div>
        <x-icon name="person" size="16px" class="mr-2"></x-icon>
        <span>{{ nickname }}</span>
      </div>
      <div class="flex gc-2">
        <a-tooltip content="清空所有消息">
          <x-icon
            name="trash"
            pointer
            bg
            color="var(--pink)"
            @click="clearMessage"
          />
        </a-tooltip>
        <a-tooltip content="刷新新的消息">
          <x-icon
            name="arrow-repeat"
            pointer
            bg
            @click="getNewMessage"
          ></x-icon>
        </a-tooltip>
        <a-tooltip content="设置">
          <x-icon name="gear" pointer bg></x-icon>
        </a-tooltip>
      </div>
    </div>
    <!-- 消息体 -->
    <div class="chat-content flex-1 px-16 flex flex-col gr-2" ref="chatContent">
      <!-- 小心内容 -->
      <div
        class="flex"
        v-for="item in messageList"
        :class="[{ 'flex-d': item.username === nickname }]"
      >
        <div class="message flex flex-col">
          <div
            class="message-title flex align-center gc-4"
            :class="{ 'flex-row-reverse': item.username === nickname }"
          >
            <span class="message-avatar"></span>
            <span class="text-12">{{ item.username }}</span>
            <span class="text-8 message-time text-999">
              {{ item.time }}
            </span>
          </div>
          <div
            class="message-body mt-8 px-16 text-12"
            :class="[{ 'w-100': item.username === nickname }]"
            :style="{
              width: item.username === nickname ? '100%' : 'fit-content',
            }"
          >
            <!-- 普通文本 -->
            <div
              v-if="item.type == MessageType.TEXT"
              @dblclick="copy(item.content)"
              class="cursor-pointer"
            >
              {{ item.content }}
            </div>
            <!-- 图片 -->
            <div v-if="item.type == MessageType.IMAGE" class="flex flex-s py-4">
              <img draggable="true" :src="item.content" alt="" width="100" />
            </div>
            <!-- JSON -->
            <div
              v-if="item.type == MessageType.JSON"
              class="flex flex-s py-4"
              draggable="true"
              @dragstart="dragstart(item)"
            >
              <div class="flex justify-between w-100">
                <x-icon name="filetype-json"></x-icon>
                <span>json文件</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <!-- 输入框 -->
    <div class="chat-input flex align-center py-4">
      <div class="flex-1 relative">
        <input
          type="text"
          @keydown.enter="addNewMessage"
          class="w-100"
          v-model="content"
          v-focus
          placeholder="在这里输入聊天消息"
        />
        <div class="chat-tools flex flex-s gc-2">
          <a-tooltip content="文件上传">
            <x-icon
              name="card-image"
              pointer
              size="20px"
              @click="upload"
            ></x-icon>
          </a-tooltip>

          <a-tooltip content="多文本输入">
            <x-icon
              name="textarea"
              pointer
              size="20px"
              v-tooltip.top="'多文本输入'"
            ></x-icon>
          </a-tooltip>
        </div>
      </div>
      <div class="chat-comfirm" @click="addNewMessage">确定</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  addFromRedis,
  delFromRedis,
  getFromRedis,
  updateFile,
} from "@/api/service/utils";
import { RedisEnum } from "@/data/system/redis.enum";
import { getNickname } from "@/store/modules/user/utils";
import { isJson, useUploadFile } from "@/utils/file";
import { isImage } from "@/utils/reg";
import { copyText, formatDate } from "@/utils/utils";
import { Message } from "@arco-design/web-vue";
import { nextTick, onMounted, onUnmounted, ref } from "vue";
enum MessageType {
  TEXT = "TEXT",
  IMAGE = "IMAGE",
  JSON = "JSON",
}
/**
 * todo: 复制文字
 *
 * */
const copy = (text: string) => {
  copyText(text);
  Message.success("成功复制");
};
/**
 * todo: 添加消息
 *
 * */
const pushMessage = async (message: string, type: MessageType) => {
  if (isJson(message)) {
    type = MessageType.JSON;
  }
  messageList.value.push({
    username: nickname,
    content: message,
    time: formatDate(new Date()),
    type,
  });
  var result = await addFromRedis({
    keyword: RedisEnum.MESSAGE,
    content: JSON.stringify(messageList.value),
  });
  if (result.code === 200) {
    getNewMessage();
    content.value = "";
  }
};

/* 上传图片 */
const upload = async () => {
  var file = await useUploadFile();

  if (isImage(file.name)) {
    var result = await updateFile(file);
    var { data } = result.data;
    pushMessage(data, MessageType.IMAGE);
  }
};
var nickname = getNickname();
const chatContent = ref();
const autoGetMessage = ref(true);
let clearFlag: any = 0;
/**
 * todo: 滑动到底部
 *
 * */
const scrollToBottom = () => {
  var chatDom = chatContent.value as HTMLElement;
  chatDom.scrollTo({
    top: chatDom.scrollHeight,
  });
};
const messageList = ref([] as Array<any>);
/* 消息内容 */
const content = ref("");

/**
 * todo:轮询用户信息
 *
 * */
const interval = async () => {
  clearFlag = setInterval(() => {
    getNewMessage();
  }, 3000);
};

onUnmounted(() => {
  clearInterval(clearFlag);
});

/* 首次加载 */
onMounted(async () => {
  if (autoGetMessage.value) {
    interval();
  }
  getNewMessage();
});
/**
 * todo: 获取新消息
 *
 * */
const getNewMessage = async () => {
  var message = await getFromRedis(RedisEnum.MESSAGE);
  var { data } = message;
  if (!data) {
    messageList.value = [];
    return;
  } else {
    messageList.value = JSON.parse(data);
  }
  nextTick(() => {
    scrollToBottom();
  });
};
/**
 * todo: 添加新的消息
 *
 * */
const addNewMessage = async () => {
  if (!content.value) return;
  pushMessage(content.value, MessageType.TEXT);
};

/**
 * todo: 清空所有消息
 *
 * */
const clearMessage = async () => {
  var res = await delFromRedis(RedisEnum.MESSAGE);
  if (res.code === 200) {
    getNewMessage();
  }
};

/**
 * todo: 拖拽
 *
 * */
const dragstart = (item: any) => {
  const e = window.event as DragEvent;
  e.dataTransfer?.setData("template-data", item.content);
};
</script>

<style lang="scss" scoped>
.chat-room {
  border-radius: $radius-small;
  .message {
    .message-avatar {
      width: 12px;
      height: 12px;
      background-color: #999;
      border-radius: 50%;
    }
    .message-body {
      background-color: white;
      width: fit-content;
      border-radius: $radius-small;
      line-height: 32px;
      user-select: text !important;
    }
    .message-time {
      zoom: 0.8;
      width: 130px;
    }
  }
  background-color: #eee;
  border: 1px solid #f6f8fc;
  .chat-title {
    background-color: #5a5a5ae1;
    color: white;
    border-radius: $radius-small;
    position: sticky;
    top: 0;
  }
  .chat-comfirm {
    border: 1px solid $primary;
    border-top-right-radius: $radius-small;
    border-bottom-right-radius: $radius-small;
    color: $primary;
    padding: 2px 14px;
    line-height: 26px;
  }
  .chat-content {
    overflow-y: auto;
    border-radius: $radius-small;
  }
  .chat-input {
    background-color: white;
    cursor: pointer;
    input {
      border: 1px solid #eee;
      line-height: $item-height;
    }
  }
  .chat-tools {
    position: absolute;
    background-color: #eee;
    padding: 0 8px;
    right: 0;
    height: $item-height;
    top: 0;
  }
}
</style>
