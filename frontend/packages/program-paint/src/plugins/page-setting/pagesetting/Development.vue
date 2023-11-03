<template>
  <div class="development">
    <div class="pt-4">
      <a-card
        :title="t['导出JSON']"
        :bordered="false"
        :body-style="{ padding: '0px' }"
      >
        <ul class="actions-list">
          <li
            v-for="(item, key) in actionList"
            :key="key"
            class="flex justify-between align-center pl-8"
          >
            <div class="text-12">{{ item.text }}</div>
            <div class="actions">
              <a-tooltip :content="t['查看']">
                <x-icon name="eye" @click="item.lookup()"></x-icon>
              </a-tooltip>
              <a-tooltip :content="t['下载']">
                <IconDownload @click="item.download()"></IconDownload>
              </a-tooltip>
            </div>
          </li>
        </ul>
      </a-card>
    </div>
    <a-divider />
    <div :title="t['信息查看']">
      <IconListVue :icon-list="infoList"></IconListVue>
    </div>
    <a-divider style="background-color: var(--pink)" />
    <div :title="t['清空缓存']" title-color="var(--pink)">
      <IconListVue bg="var(--pink)" :icon-list="storeList"></IconListVue>
    </div>

    <ComfirmBox
      v-model:show="comfirmBox.show"
      :desc="comfirmBox.desc"
      :comfirm="comfirmBox.confirm"
    ></ComfirmBox>
  </div>
</template>

<script setup lang="ts">
  import { showNotepad } from '@/plugins/notepad';
  import { shapeList } from '@/data/bus/shapes';
  import { stageConfig } from '@/data/bus/stage';
  import { downloadText } from '@/utils/utils';
  import { nanoid } from 'nanoid';
  import { ref } from 'vue';
  import { tips } from '@/data/system/tips';
  import IconListVue from '@/views/paint/modules/components/icon-list/IconList.vue';
  import ComfirmBox from '@/views/paint/modules/components/comfirm-box/ComfirmBox.vue';
  import { deleteUserInfo, getUserInfo } from '@/store/modules/user/utils';
  import translate from '@/hook/useTranslate';
  import XIcon from '@/components/icons/index.vue';

  const t = translate('模板模块');
  const comfirmBox = ref({
    show: false,
    confirm: null as any,
    title: '',
    desc: '',
  });
  const actionList = ref([
    {
      text: t.value['所有JSON'],
      lookup() {
        const json = {
          shapeList: shapeList.value,
          stage: stageConfig.value,
        };
        showNotepad('', JSON.stringify(json, null, 2));
      },
      download() {
        const json = {
          shapeList: shapeList.value,
          stage: stageConfig.value,
        };
        downloadText(JSON.stringify(json, null, 2), `${nanoid()}.json`);
      },
    },
    {
      text: t.value['画布JSON'],
      lookup() {
        showNotepad('', JSON.stringify(stageConfig.value, null, 2));
      },
      download() {
        downloadText(
          JSON.stringify(stageConfig.value, null, 2),
          `${nanoid()}.json`
        );
      },
    },
    {
      text: t.value['图形JSON'],
      lookup() {
        showNotepad('', JSON.stringify(shapeList.value, null, 2));
      },
      download() {
        downloadText(
          JSON.stringify(shapeList.value, null, 2),
          `${nanoid()}.json`
        );
      },
    },
  ]);
  const infoList = ref([
    {
      icon: 'person',
      desc: t.value['查看用户信息'],
      event() {
        showNotepad('', JSON.stringify(getUserInfo(), null, 2));
      },
    },
    {
      icon: 'info-circle',
      desc: t.value['查看快捷键提示'],
      event() {
        showNotepad('快捷键提示', tips);
      },
    },
  ]);
  const storeList = ref([
    {
      icon: 'person-fill-x',
      desc: t.value['删除用户信息'],
      event() {
        // deleteUserInfo();
        comfirmBox.value.show = true;
        comfirmBox.value.desc = t.value['将会清除所有用户信息'];
        comfirmBox.value.confirm = deleteUserInfo;
      },
    },
    {
      icon: 'terminal-x',
      desc: t.value['重置系统'],
      event() {
        comfirmBox.value.desc = t.value['将会清除所有系统设置'];
        comfirmBox.value.confirm = function () {
          localStorage.setItem('system', '');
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
