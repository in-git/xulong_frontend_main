<template>
  <div>
    <ul v-for="item in data" :key="item.id">
      <li>
        <div
          class="flex align-center gc-4 px-4 folder-item"
          :class="[`pl-${item.deep! * 4}`, { active: item.id === currentTree.id }]"
          @click="selectTree(item)"
        >
          <div class="icon">
            <template v-if="item.children.length > 0">
              <template v-if="!item.expand">
                <IconRight @click.stop="item.expand = !item.expand" />
              </template>
              <template v-else>
                <IconDown @click.stop="item.expand = !item.expand" />
              </template>
            </template>
          </div>

          <IconFolder style="color: orange" :size="20" />
          <div class="title">{{ item.title }}</div>
        </div>
      </li>
      <div v-if="item.children.length > 0 && item.expand">
        <Tree :data="item.children"></Tree>
      </div>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { inject, Ref } from "vue";
import { ITree } from "../types";

const currentTree = inject<Ref<ITree>>("tree")!;

defineProps<{
  data: ITree[];
}>();

const selectTree = (item: ITree) => {
  currentTree.value = item;
};
</script>

<style lang="scss" scoped>
ul {
  li {
    line-height: 32px;
    cursor: pointer;
    user-select: none;

    .folder-item {
      &:hover {
        background: var(--color-neutral-2);
      }
    }
  }
  .active {
    background: rgb(var(--arcoblue-1)) !important;
    color: rgb(var(--orange-6));
  }
  .title {
    width: 80px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}
.icon {
  width: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
