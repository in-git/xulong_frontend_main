<template>
  <div class="flex gc-8 align-center">
    <a-dropdown>
      <a-button>{{ t['主题'] }} <icon-caret-down /> </a-button>
      <template #content>
        <div style="width: 120px" class="px-16">
          <a-doption @click="setTheme('light')">{{ t['明亮'] }}</a-doption>
          <a-doption @click="setTheme('dark')">{{ t['黑暗'] }}</a-doption>
        </div>
      </template>
    </a-dropdown>
    <a-button type="text" @click="showExcel = true">
      {{ t['批量更新'] }}
    </a-button>
    <!-- <a-button  @click="showFontModal=true">{{ tc['字体'] }}</a-button> -->
    <a-button v-auth="userInfo" type="text" @click="audit.visiable = true">
      审核
    </a-button>

    <a-popover position="br" trigger="click">
      <a-button type="outline">
        <icon-translate :size="14" />
        <icon-caret-down />
      </a-button>
      <template #content>
        <a-space
          fill
          direction="vertical"
          style="width: 120px"
          class="text-center"
        >
          <a-button
            v-for="(item, key) in langList"
            :key="key"
            long
            @click="setLang(item.key)"
          >
            <div v-if="item.value === '中文'"> Chinese </div>
            <div v-else>
              {{ item.value }}
            </div>
          </a-button>
          <!-- <a-divider :type="'double'">
            <span class="text-12 text-nowrap">
              {{ t["语言选择"] }}
            </span>
          </a-divider> -->

          <a-button v-auth="userInfo" long>
            <a :href="langFile" download="file.xlsx" target="_blank">
              {{ t['翻译文件'] }}<icon-download />
            </a>
          </a-button>

          <a-button v-auth="userInfo" long @click="updateTranslationFile">
            {{ t['更新翻译'] }}
          </a-button>
        </a-space>
      </template>
    </a-popover>
    <a-divider direction="vertical"></a-divider>
    <a-dropdown :popup-max-height="false" position="br">
      <div class="cursor-pointer"> <IconUser /> {{ userInfo?.userName }} </div>
      <template #content>
        <div class="user-info">
          <div class="flex align-center justify-between">
            <div>
              <a-image :src="userPng" width="32"></a-image>
            </div>
            <div>
              <div class="text-16">{{ userInfo?.userName }}</div>
              <div class="text-12 text-999">{{ userInfo?.telephone }}</div>
            </div>
          </div>
          <a-divider></a-divider>
          <a-doption @click="showUserModal = true">
            <IconUser />
            {{ t['个人中心'] }}
          </a-doption>
          <a-doption @click="logout">
            <IconLayout />
            {{ t['退出登录'] }}
          </a-doption>
        </div>
      </template>
    </a-dropdown>

    <a-modal
      v-if="userInfo?.admin"
      v-model:visible="audit.visiable"
      width="800px"
      title="操作"
    >
      <Audit />
    </a-modal>

    <FontVue></FontVue>
  </div>
</template>

<script setup lang="ts">
  import { deleteUserInfo, getUserInfo } from '@/store/modules/user/utils';
  import { ref, onBeforeMount, onMounted, computed } from 'vue';
  import { useRouter } from 'vue-router';
  import { getLangList, setLang } from '@/i18n';
  import translate from '@/hook/useTranslate';
  import { useUploadFile } from '@/utils/file';
  import { updateFile } from '@/api/service/utils';
  import { Message } from '@arco-design/web-vue';
  import { getTheme } from '@/store/modules/system/system.utils';
  import userPng from '@/assets/image/user.png';
  import { showUserModal } from '../bus';

  import Audit from './Audit.vue';
  import FontVue from '../../function/font/Font.vue';
  import { showExcel } from '../../function/excel/bus';

  const userInfo = computed(() => {
    return getUserInfo();
  });
  const router = useRouter();
  const t = translate('系统主页');
  const audit = ref({
    visiable: false,
  });

  /**
   * 注释:退出登陆
   *
   * */
  const langList = ref([] as Array<any>);
  const logout = () => {
    deleteUserInfo();
    router.push('/');
    localStorage.setItem('lang', '');
  };

  const host = import.meta.env.VITE_BASEURL;
  const langFile = `${host}/profile/download/NEW_LANGUAGE_FILE.xlsx`;
  const updateTranslationFile = async () => {
    const file = await useUploadFile(
      'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    );
    const url = '/v2/sys/api/language';
    const res = await updateFile(file, url);
    if (res.status === 200 && res.data.code === 200) {
      Message.success(res.data.msg);
    } else {
      Message.warning(res.data.msg);
    }
  };

  /**
   * 注释:切换主题
   *
   * */
  const setTheme = (theme: string) => {
    document.body.setAttribute('arco-theme', theme || 'dark');
    const themeConfig = getTheme();
    themeConfig.value = theme;
  };
  onMounted(() => {
    const themeConfig = getTheme();
    document.body.setAttribute('arco-theme', themeConfig.value);
  });
  onBeforeMount(async () => {
    langList.value = await getLangList();
  });
</script>

<style lang="scss" scoped>
  .nav-button {
    background-color: #333;
    color: white;
    line-height: 32px;
    padding: 0 12px;
    border-radius: 8px;
    cursor: pointer;
    border: 1px solid transparent;
    user-select: none;
    &:hover {
      background-color: #444;
      border: 1px solid #000;
    }
  }
  .user-info {
    width: 160px;
    padding: 8px 16px;
  }
</style>
