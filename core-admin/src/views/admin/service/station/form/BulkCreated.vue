<template>
  <div>
    <BulkUploadWithResult url="/station/station/warehouse/xlsx">
      <h3>{{ t["上传文件，批量入库"] }}</h3>
    </BulkUploadWithResult>
  </div>
</template>

<script setup lang="ts">
const t = translate("基站管理");
</script>

<style lang="scss" scoped></style>
