<template>
  <div>
    <a-card :body-style="{ padding: '0' }" class="image-card" :class="{ active }">
      <div class="info">
        <div>{{ formatBytes(item.bytes) }}</div>
      </div>
      <div class="actions" v-if="store.$state.user.deptId === item.deptId && allowEdit">
        <div class="icon bg-blue-500" @click="emit('edit')">
          <IconEdit />
        </div>
        <a-popconfirm :content="tc['是否执行']" @ok="emit('del')">
          <div class="icon bg-red-500">
            <IconDelete />
          </div>
        </a-popconfirm>
      </div>

      <!-- 封面图片 -->
      <div v-if="item.status === '0'" class="media">
        <img v-if="item.type === '0'" height="120" fit="contain" :src="item.uri" />
        <video
          v-else-if="item.type === '1'"
          :key="item.uri"
          controls
          :src="item.uri"
          height="120"
          controlslist="nodownload"
        ></video>
      </div>
      <div v-else-if="item.status === '1'" class="media audit">{{ t["正在审核"] }}</div>
      <div v-else-if="item.status === '2'" class="media reject">
        {{ item.reason }}
      </div>
      <!--  -->
      <div class="p-2">
        <a-badge :color="reviewStatusList[item.status].color" :count="1" dot :offset="[6, -2]">
          <span class="text-gray-500 text-[12px]">
            {{ t[reviewStatusList[item.status].title] }}
          </span>
        </a-badge>
        <a-tooltip :content="item.name">
          <div class="text-nowrap line-clamp-1">
            {{ item.name }}
          </div>
        </a-tooltip>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { Library } from "@/api/service/library/types";
import { reviewStatusList } from "@/data/system/options";
import { userStore } from "@/store/modules/user/user";
import { formatBytes } from "@/utils/format";

const store = userStore();
const emit = defineEmits(["edit", "del"]);
const t = translate("素材库");
const tc = translate("公共模块");
defineProps<{
  item: Library;
  allowEdit?: boolean;
  active?: boolean;
}>();
</script>

<style lang="scss" scoped>
.active {
  border: 1px solid var(--primary);
}
.image-card {
  .actions {
    @apply absolute bottom-0 left-0 flex justify-center  gap-2 z-10 opacity-0  w-full py-2;
    background-color: #0f0f0fda;
  }
  .info {
    @apply absolute top-0 right-0 text-[12px] z-10 bg-[#0f0f0fda] text-white opacity-0;
  }
  .icon {
    @apply center cursor-pointer w-[24px] h-[24px] text-white;
  }

  .media {
    @apply h-[140px] overflow-hidden p-0 center w-full bg-slate-1;
    img,
    video {
      width: 100%;
      height: 80%;
      object-fit: contain;
    }
  }
  &:hover {
    cursor: pointer;
    .actions {
      opacity: 1;
    }

    .info {
      opacity: 1;
    }
  }
}
</style>
