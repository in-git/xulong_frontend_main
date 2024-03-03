<template>
  <div class="painter-head px-12 core-head justify-between">
    <Icon @click="goBack">
      <LeftOutlined />
    </Icon>

    <div class="flex gc-6 name">
      <div>Name</div>
      <EditOutlined class="icon" />
    </div>

    <div>
      <Icon>
        <SettingOutlined />
      </Icon>
    </div>
  </div>
</template>

<script setup lang="ts">
import Icon from '@/components/icon/Icon.vue';
import { LeftOutlined } from '@ant-design/icons-vue';

const router = useRouter();
const goBack = () => {
  router.go(-1);
};
</script>

<style lang="scss" scoped>
.painter-head {
  background: white;
  border-bottom: 1px solid #ddd;
  height: 48px;
  .name {
    .icon {
      opacity: 0;
    }
    &:hover {
      .icon {
        opacity: 1;
      }
    }
  }
}
</style>
