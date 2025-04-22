<template>
  <div>
    <a-card :title="t['皮肤管理']">
      <div class="flex">
        <a-form :model="{}">
          <a-form-item label-col-flex="100px" :label="tc['搜索']">
            <div>
              <a-input-search
                @search="emit('search')"
                v-model="skinName"
                :disabled="false"
                allow-clear
              ></a-input-search>
            </div>
          </a-form-item>
          <a-form-item :label="t['选择主题']" field="groupsId" label-col-flex="100px">
            <!-- <a-input v-model="form.groupsId"></a-input> -->
            <lcd-theme-selector
              @change="emit('search')"
              class="w-[300px]"
              v-model="groupsId"
            ></lcd-theme-selector>
          </a-form-item>
        </a-form>
      </div>
      <div>
        <a-button type="primary" @click="emit('create')">{{ tc["新建"] }}</a-button>
        <a-button @click="emit('reload')">{{ tc["刷新"] }}</a-button>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { IQuery } from "@/interface/http/IAxios";

const tc = translate("公共模块");
const t = translate("皮肤套装");
const emit = defineEmits(["create", "reload", "search"]);
const skinName = defineModel<string>("skinName");
const groupsId = defineModel<string>("groupsId");

defineProps<{
  query: IQuery;
}>();
</script>

<style lang="scss" scoped></style>
