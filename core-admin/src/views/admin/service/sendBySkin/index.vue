<template>
  <div class="pb-5">
    <a-card title="选择设备" class="mb-4">
      <LcdDeviceSelector v-model:type="form.type" v-model:object="form.objects"></LcdDeviceSelector>
    </a-card>
    <SkinSelector :cols="6" v-model="form.skinId" :theme-id="form.groupsId" />
    <div class="text-left mt-4">
      <button :disabled="!form.skinId" @click="send" class="send">下发</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ISendParams, ISkin, ISkinItem, listSkins, sendBySkin } from "@/api/service/skin";
import { DeviceTypeEnum } from "@/enum/system.enum";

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
