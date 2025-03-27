<template>
  <div class="pb-5">
    <a-card title="" class="mb-4" :bodyStyle="{ height: '300px', overflow: 'auto' }">
      <template #title>
        <a-button>
          <template #icon>
            <IconArrowLeft />
          </template>
          返回
        </a-button>
      </template>
      <LcdDeviceSelector v-model:type="form.type" v-model:object="form.objects"></LcdDeviceSelector>
    </a-card>
    <div class="h-[400px] overflow-y-auto">
      <SkinSelector cols="grid-cols-8" v-model="form.skinId" :theme-id="form.groupsId" />
    </div>

    <div class="text-left mt-4">
      <button :disabled="!form.skinId" @click="send" class="send">下发</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ISendParams, ISkin, ISkinItem, listSkins, sendBySkin } from "@/api/service/skin";
import { DeviceTypeEnum } from "@/enum/system.enum";
import { IconArrowLeft, IconBackward } from "@arco-design/web-vue/es/icon";

const form = ref<ISendParams>({
  groupsId: "",
  skinId: "",
  type: DeviceTypeEnum.ALL,
  objects: []
});
const query = useQuery<ISkin>({
  pageSize: 50
});

const route = useRoute();

onMounted(() => {
  const { groupsId } = route.query;
  query.value.groupsId = groupsId as string;
  form.value.groupsId = groupsId as string;
});

const send = () => {
  sendBySkin(form.value);
};
</script>

<style lang="scss" scoped>
button.send {
  width: 120px;
  height: 36px;
  background: none;
  border: none;
  outline: none;
  border: 1px solid #9b9b9b;
  cursor: pointer;
  background: var(--primary);
  color: white;
}
button:disabled {
  background: #9b9b9b;
}
</style>
