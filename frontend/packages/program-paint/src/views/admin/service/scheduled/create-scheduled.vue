<template>
  <div class="px-16 flex gr-8 w-100 gc-4 create-scheduled flex flex-s">
    <div class="inner relative">
      <div class="frame-bg">
        <div class="frame-body  flex flex-col h-100">
          <div class="main-content flex-1">
            <div class="close">
              <a-button size="small" status="danger" @click="onClose">
                <icon-close></icon-close>
              </a-button>
            </div>
            <component :is="currentStep.component"></component>
          </div>

        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { currentStep} from './step';

const emit = defineEmits(["onClose"]);


const onClose = () => {
  emit("onClose");
};
</script>

<style lang="scss" scoped>
.create-scheduled {
  width: 100%;
  height: 100vh;
  background-color: #02020277;
  position: fixed;
  top: 0;
  z-index: 100;
  left: 0;
  .inner {
    width: 60%;
    height: 96%;
    background-color: white;
  }
}

.frame-bg {
  padding: 40px;
  height: 100%;
  background: var(--color-fill-2);
}

.frame-body {
  display: flex;
}

.footer {
  text-align: right;
}
.frame-main {
  width: 100%;
}

.main-content {
  text-align: center;
  height: 100%;
}
.close {
  position: absolute;
  top: 0;
  right: 0;
}
</style>
