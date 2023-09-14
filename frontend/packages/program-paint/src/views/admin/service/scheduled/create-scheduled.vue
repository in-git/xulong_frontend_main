<template>
  <div class="px-16 flex gr-8 w-100 gc-4 create-scheduled flex flex-s">
    <div class="inner relative">
      <div class="frame-bg">
        <div class="frame-body h-100">
          <div class="frame-aside">
            <a-steps :current="current.step" direction="vertical">
              <a-step
                v-for="(item, key) in steps"
                :key="key"
                @click="setStep(item)"
              >
                {{ item.name }}
              </a-step>
            </a-steps>
          </div>
          <div class="frame-main">
            <div class="main-content">
              <div class="close">
                <a-button size="small" status="danger" @click="onClose">
                  <icon-close></icon-close>
                </a-button>
              </div>
              <component :is="current.component"></component>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import BaseConfig from "./config/Config.vue";
import TemplateVue from "./template/Template.vue";
import Product from "./product/Product.vue";
import { ref } from "vue";
import { markRaw } from "vue";

type Step = {
  name: string;
  component: any;
  step: number;
};
const emit = defineEmits(['onClose'])
const steps = ref<Step[]>([
  {
    name: "基本配置",
    component: markRaw(BaseConfig),
    step: 1,
  },
  {
    name: "选择商品",
    component: markRaw(Product),
    step: 2,
  },
  {
    name: "选择模板",
    component: markRaw(TemplateVue),
    step: 3,
  },
]);

const setStep = (item: Step) => {
  current.value = item;
};
const current = ref<Step>({
  step: 1,
  component: markRaw(BaseConfig),
  name: "基本配置",
});

const onClose = ()=>{
  emit("onClose")
}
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
    width: 96%;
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
  background: var(--color-bg-2);
}

.frame-aside {
  padding: 24px;
  height: 100%;
  border-right: 1px solid var(--color-border);
}

.frame-main {
  width: 100%;
}

.main-content {
  text-align: center;
  height: 100%;
}
.close{
  position: absolute;
  top: 0;
  right: 0;
}
</style>
