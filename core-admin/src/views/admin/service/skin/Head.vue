<template>
  <div>
    <a-card title="皮肤管理">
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
          <a-form-item label="选择主题" field="groupsId" label-col-flex="100px">
            <!-- <a-input v-model="form.groupsId"></a-input> -->
            <lcd-theme-selector
              @change="emit('search')"
              class="w-[300px]"
              v-model="groupsId"
            ></lcd-theme-selector>
          </a-form-item>
          <a-form-item label="数据范围" field="groupsId" label-col-flex="100px">
            <!-- <a-input v-model="form.groupsId"></a-input> -->
            <div>
              <Scope
                @change="emit('search')"
                type="radio"
                :include="['-', '0', '4', '5']"
                v-model="query.scope"
              />
            </div>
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
import Scope from "@/components/selector/Scope.vue";
import { IQuery } from "@/interface/http/IAxios";

const tc = translate("公共模块");
const emit = defineEmits(["create", "reload", "search"]);
const skinName = defineModel<string>("skinName");
const groupsId = defineModel<string>("groupsId");

defineProps<{
  query: IQuery;
}>();
</script>

<style lang="scss" scoped></style>
