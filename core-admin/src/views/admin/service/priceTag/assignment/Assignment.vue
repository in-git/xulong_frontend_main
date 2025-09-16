<template>
  <a-modal width="800px" :title="t['分配']" v-model:visible="visible" :footer="false">
    <div class="min-h-[600px] flex flex-col">
      <a-tabs>
        <a-tab-pane key="1" :title="t['批量迁移']">
          <Migration></Migration>
        </a-tab-pane>
        <a-tab-pane key="2" :title="t['少量迁移']">
          <Part></Part>
        </a-tab-pane>
        <a-tab-pane key="3" :title="t['整店迁移']">
          <Overall></Overall>
        </a-tab-pane>
      </a-tabs>
    </div>
  </a-modal>
</template>

<script setup lang="ts">
import Migration from "./Migration.vue";
import Overall from "./Overall.vue";
import Part from "./Part.vue";
const visible = defineModel<boolean>();
const t = translate("公共模块");
</script>

<style lang="scss" scoped></style>
