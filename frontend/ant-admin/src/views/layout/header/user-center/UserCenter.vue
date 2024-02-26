<template>
  <div>
    <div class="user-center" ref="userCenterRef">
      <a-flex vertical :gap="12">
        <a-flex justify="space-between" align="center">
          <h3 class="text-bold">User center</h3>
          <Icon @click="close">
            <CloseOutlined />
          </Icon>
        </a-flex>

        <a-card :body-style="{ padding: 0 }" :bordered="false" :loading="loading">
          <div class="descriptions" v-if="userInfo">
            <a-descriptions :column="1">
              <a-descriptions-item label="Nickname">
                {{ userInfo.user.nickName }}
              </a-descriptions-item>
              <a-descriptions-item label="UserName">
                {{ userInfo.user.userName }}
              </a-descriptions-item>
              <a-descriptions-item label="Telephone">
                {{ userInfo.user.telephone }}
              </a-descriptions-item>
              <a-descriptions-item label="Email">{{ userInfo.user.email }}</a-descriptions-item>
              <a-descriptions-item label="IP">{{ userInfo.user.loginIp }}</a-descriptions-item>
              <a-descriptions-item label="Lang">{{ userInfo.user.lang }}</a-descriptions-item>
            </a-descriptions>
          </div>
          <a-empty v-else></a-empty>
        </a-card>

        <div>
          <a-menu>
            <a-menu-item v-for="item in menus" :key="item.key" @click="item.action">
              {{ item.title }}
              <template #icon>
                <component :is="item.icon"></component>
              </template>
            </a-menu-item>
            <a-sub-menu title="Select Lang">
              <template #icon>
                <TranslationOutlined />
              </template>
              <a-menu-item>English</a-menu-item>
            </a-sub-menu>
          </a-menu>
        </div>
        <a-button type="primary" danger block @click="logout">Logout</a-button>
      </a-flex>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { UserInfo } from '@/api/modules/user/types';
import { userProfile } from '@/api/modules/user/user';
import Icon from '@/components/icon/Icon.vue';
import { openWin } from '@/data/config/window';
import { setToken } from '@/store/user/utils';
import { CloseOutlined, EditFilled, TranslationOutlined } from '@ant-design/icons-vue';
import { onClickOutside } from '@vueuse/core';
import Profile from './Profile.vue';

const userCenterRef = ref();
const userInfo = ref<UserInfo>();
const router = useRouter();
const loading = ref(true);

const menus = [
  {
    title: 'Edit Profile',
    icon: markRaw(EditFilled),
    key: 'edit',
    action() {
      openWin({
        title: '个人中心',
        component: markRaw(Profile),
      });
    },
  },
];

/* When viewing user information */
const getUserProfile = async () => {
  loading.value = true;
  const { data } = await userProfile();
  userInfo.value = data.data;
  loading.value = false;
};

onMounted(async () => {
  getUserProfile();
});

const emit = defineEmits(['close']);

const close = () => {
  emit('close');
};

onClickOutside(userCenterRef, () => {
  close();
});

const logout = () => {
  setToken('');
  router.push({
    name: 'login',
  });
};
</script>

<style lang="scss" scoped>
.user-center {
  position: absolute;
  width: 320px;
  height: fit-content;
  background: white;
  right: 0;
  top: calc(100% + 12px);
  box-shadow: 0 6px 16px 0 #0404040f;
  line-height: initial;
  padding: 12px 16px;
  border-radius: var(--radius);
  h3 {
    color: #090c14;
  }
  .descriptions {
    padding: 12px;
    padding-bottom: 0;
    background: #f3f3f3;
  }
}
</style>
