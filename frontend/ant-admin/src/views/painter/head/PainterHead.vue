<template>
  <div class="painter-head px-12 core-head justify-between">
    <Icon @click="goBack">
      <LeftOutlined />
    </Icon>

    <div class="flex gc-6 name">
      <div v-if="!edit">
        {{ stageConfig.name || 'Untitled' }}
        <EditOutlined @click="edit = !edit" class="icon" />
      </div>

      <input
        placeholder="Please input name"
        @blur="edit = !edit"
        v-focus
        type="text"
        v-model="stageConfig.name"
        v-input-select
        v-else
      />
    </div>

    <div class="flex align-center g-8">
      <Icon>
        <SettingOutlined />
      </Icon>
      <a-button type="primary">Save</a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import Icon from '@/components/icon/Icon.vue';
import { LeftOutlined } from '@ant-design/icons-vue';
import { stageConfig } from '../data/stage';

const edit = ref(false);

const router = useRouter();
const goBack = () => {
  router.go(-1);
};
</script>

<style lang="scss" scoped>
@import './style';
</style>
