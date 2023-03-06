<template>
  <div class="chat-room h-100 flex flex-col gr-2">
    <div
      class="text-bold flex justify-between align-center chat-title py-2 px-4"
    >
      <div>标题</div>
      <div class="flex">
        <div class="action p-1 px-2">方案</div>
        <x-icon name="list"></x-icon>
      </div>
    </div>
    <!-- 消息体 -->
    <div class="chat-content flex-1 p-2">
      <div class="message">
        <div class="message-title flex align-center gc-4">
          <span class="message-avatar"></span>
          <span class="text-12">YOUR NAME</span>
          <span class="text-8 message-time text-999">
            {{ new Date().getFullYear() }}
          </span>
        </div>
        <div class="message-body mt-2 p-2 text-12">
          Lorem ipsum dolor sit amet co
        </div>
      </div>
    </div>
  </div>
</template>

<script setup></script>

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
    }
    .message-time {
      zoom: 0.8;
    }
  }
  background-color: #eff3f8;
  border: 1px solid #f6f8fc;
  .chat-title {
    background-color: #ffffff7a;
    position: sticky;
    top: 0;
  }
  .action {
    border: 1px solid $primary;
    border-radius: $radius-small;
    color: $primary;
  }
  .chat-content {
  }
}
</style>
