<template>
  <div class="chat-room h-100 flex flex-col gr-2">
    <div
      class="text-bold flex justify-between align-center chat-title py-2 px-4"
    >
      <div>
        <x-icon name="person" size="16px" class="mr-2"></x-icon>
        <span>{{ nickname }}</span>
      </div>
      <div class="flex">
        <x-icon
          name="trash"
          pointer
          bg
          v-tooltip.top="'清空所有消息'"
          color="var(--pink)"
          @click="clearMessage"
        />
        <x-icon
          name="arrow-repeat"
          pointer
          bg
          v-tooltip.top="'刷新新的消息'"
          @click="getNewMessage"
        ></x-icon>
        <x-icon name="gear" pointer bg v-tooltip.top="'设置'"></x-icon>
      </div>
    </div>
    <!-- 消息体 -->
    <div class="chat-content flex-1 px-4 flex flex-col gr-2" ref="chatContent">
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
            class="message-body mt-2 px-2 text-12"
            :class="[{ 'w-100': item.username === nickname }]"
            :style="{
              width: item.username === nickname ? '100%' : 'fit-content',
            }"
          >
            <!-- 普通文本 -->
            <div v-if="item.type==MessageType.TEXT">
              {{ item.content }}
            </div>
          </div>
        </div>
      </div>
    </div>
    <!-- 输入框 -->
    <div class="chat-input flex align-center py-2">
      <div class="flex-1">
        <input
          type="text"
          @keydown.enter="addNewMessage"
          class="w-100"
          v-model="content"
          v-focus
        />
      </div>
      <div class="chat-tools">
        <div class="chat-comfirm" @click="addNewMessage">确定</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { addFromRedis, delFromRedis, getFromRedis } from "@/api/service/utils";
import { RedisEnum } from "@/data/system/redis.enum";
import { getNickname } from "@/store/utils/user";
import { formatDate } from "@/utils/utils";
import { nextTick, onMounted, onUnmounted, ref } from "vue";

enum MessageType {
  TEXT = "TEXT",
}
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

  messageList.value.push({
    username: nickname,
    content: content.value,
    time: formatDate(new Date()),
    type: MessageType.TEXT,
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
</script>

<style lang="scss" scoped>
.chat-room {
  border-radius: 4px;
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
    }
  }
  background-color: #efefef;
  border: 1px solid #f6f8fc;
  .chat-title {
    background-color: #49b6ff44;
    position: sticky;
    top: 0;
  }
  .chat-comfirm {
    border: 1px solid $primary;
    border-radius: $radius-small;
    color: $primary;
    padding: 2px 14px;
    line-height: 26px;
  }
  .chat-content {
    overflow-y: auto;
  }
  .chat-input {
    background-color: white;
    cursor: pointer;
    input {
      border: 1px solid #eee;
      line-height: $item-height;
    }
  }
}
</style>
