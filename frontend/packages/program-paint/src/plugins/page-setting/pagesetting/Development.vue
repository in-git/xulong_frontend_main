<template>
  <div class="development">
    <div class="pt-4">
      <ListHorizontal title="导出JSON">
        <ul class="actions-list">
          <li
            class="flex justify-between align-center py-4 mb-6 pl-4"
            v-for="item in actionList"
          >
            <div class="text-12">{{ item.text }}</div>
            <div class="actions">
              <x-icon
                name="eye"
                v-tooltip.top="'查看'"
                @click="item.lookup()"
              ></x-icon>
              <x-icon
                name="cloud-download"
                v-tooltip.top="'下载'"
                @click="item.download()"
              ></x-icon>
            </div>
          </li>
        </ul>
      </ListHorizontal>
    </div>
    <hr class="my-4" />
    <ListHorizontal title="信息查看">
      <IconListVue :icon-list="infoList"></IconListVue>
    </ListHorizontal>
    <hr class="my-4" style="background-color: var(--pink); height: 2px" />
    <ListHorizontal title="清空缓存" title-color="var(--pink)">
      <IconListVue bg="var(--pink)" :icon-list="storeList"></IconListVue>
    </ListHorizontal>

    <ComfirmBox
      :desc="comfirmBox.desc"
      :comfirm="comfirmBox.confirm"
      v-model:show="comfirmBox.show"
    ></ComfirmBox>
  </div>
</template>

<script setup lang="ts">
import { showNotepad } from "@/plugins/notepad";
import { shapeList } from "@/data/bus/shapes";
import { stageConfig } from "@/data/bus/stage";
import { downloadText } from "@/utils/utils";
import { nanoid } from "nanoid";
import { ref } from "vue";
import { tips } from "@/data/system/tips";
import ListHorizontal from "@/views/paint/modules/components/list-horizontal/ListHorizontal.vue";
import IconListVue from "@/views/paint/modules/components/icon-list/IconList.vue";
import ComfirmBox from "@/views/paint/modules/components/comfirm-box/ComfirmBox.vue";
import { commandConfig, setCommand } from '@/plugins/command';
import { deleteUserInfo, getUserInfo } from '@/store/modules/user/utils';
const comfirmBox = ref({
  show: false,
  confirm: null as any,
  title: "",
  desc: "",
});
let actionList = ref([
  {
    text: "所有JSON",
    lookup() {
      let json = {
        shapeList: shapeList.value,
        stage: stageConfig.value,
      };
      showNotepad("简单级记事本", JSON.stringify(json, null, 2));
    },
    download() {
      let json = {
        shapeList: shapeList.value,
        stage: stageConfig.value,
      };
      downloadText(JSON.stringify(json, null, 2), nanoid() + "json");
    },
  },
  {
    text: "画布JSON",
    lookup() {
      showNotepad("简单级记事本", JSON.stringify(stageConfig.value, null, 2));
    },
    download() {
      downloadText(
        JSON.stringify(stageConfig.value, null, 2),
        nanoid() + "json"
      );
    },
  },
  {
    text: "图形JSON",
    lookup() {
      showNotepad("简单级记事本", JSON.stringify(shapeList.value, null, 2));
    },
    download() {
      downloadText(JSON.stringify(shapeList.value, null, 2), nanoid() + "json");
    },
  },
]);
let infoList = ref([
  {
    icon: "person",
    desc: "查看用户信息",
    event() {
      showNotepad("简单级记事本", JSON.stringify(getUserInfo(), null, 2));
    },
  },
  {
    icon: "info-circle",
    desc: "查看快捷键提示",
    event() {
      showNotepad("快捷键提示", tips);
    },
  },
  {
    icon: "command",
    desc: "命令行",
    event() {
      setCommand("")
    },
  },
]);
let storeList = ref([
  {
    icon: "person-fill-x",
    desc: "删除用户信息",
    event() {
      // deleteUserInfo();
      comfirmBox.value.show = true;
      comfirmBox.value.desc = "将会清除所有用户信息";
      comfirmBox.value.confirm = deleteUserInfo;
    },
  },
  {
    icon: "terminal-x",
    desc: "重置系统",
    event() {
      comfirmBox.value.desc = "将会清除所有系统设置";
      comfirmBox.value.confirm = function () {
        localStorage.setItem("system", "");
      };
      comfirmBox.value.show = true;
    },
  },
]);
</script>

<style lang="scss" scoped>
.development {
  .left-title {
    width: 80px;
  }
}
ul.actions-list {
  li {
    background-color: #f8f8f8;
    padding: 0 8px;
    border-radius: 4px;
    height: 32px;
    cursor: pointer;
    .actions {
      display: none;
    }
    &:hover {
      background-color: $warning;
      color: white;
      .actions {
        display: initial;
      }
    }
  }
}
</style>
