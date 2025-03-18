<template>
  <div>
    <div class="h-[400px] flex flex-col">
      <section>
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
          <a-tab-pane key="4" title="回收" v-if="false">
            <Recycle></Recycle>
          </a-tab-pane>
        </a-tabs>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import Migration from "./Migration.vue";
import Overall from "./Overall.vue";
import Recycle from "./Recycle.vue";
import Part from "./Part.vue";

const t = translate("价签管理");
</script>

<style lang="scss" scoped></style>
