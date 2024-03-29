<template>
  <div>
    <a-modal v-model:visible="showRejectModal" title="Reason" :footer="false">
      <a-form :model="reasonForm" @submit-success-success="submit">
        <a-form-item label="Reason" field="reason" required>
          <a-textarea v-model="reasonForm.reason" placeholder="Please enter a reason"></a-textarea>
        </a-form-item>
        <a-button type="primary" html-type="submit"> 确定 </a-button>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { rejectLib } from "../data/curd";
import { reasonForm, showRejectModal } from "./data";

const submit = () => {
  rejectLib(reasonForm.value);
  reasonForm.value = {
    reason: "",
    resId: ""
  };
  showRejectModal.value = false;
};
</script>

<style scoped lang="scss"></style>
