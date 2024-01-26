<template>
  <div class="material-sidebar">
    <div class="px-8 folder-head">分类</div>
    <div class="mt-8">
      <Tree :data="newArr"></Tree>
    </div>
  </div>
</template>

<script setup lang="ts">
import { nanoid } from "nanoid";
import { ref } from "vue";
import { ITree } from "../types";
import Tree from "./Tree.vue";

const data: ITree[] = [
  {
    title: "标题-1",
    id: nanoid(),
    data: {
      url: "",
      type: "image"
    },
    children: [
      {
        title: "标题-1-2",
        id: nanoid(),
        data: {
          url: "",
          type: "folder"
        },
        children: [
          {
            title: "标题-2-2",
            id: nanoid(),
            data: {
              url: "http://192.168.0.166:9020/epts-api/profile/upload/template/1737749713995829248.png?r=0.826196",
              type: "image"
            },
            children: []
          }
        ]
      },
      {
        title: "标题-1-4",
        id: nanoid(),
        data: {
          url: "https://www.runoob.com/try/demo_source/movie.mp4",
          type: "video"
        },
        children: []
      }
    ]
  }
];

const addDepthToTree = (tree: ITree[], depth: number = 1): ITree[] => {
  return tree.map((node) => {
    const newNode: ITree = { ...node, deep: depth, expand: false };
    if (newNode.children.length > 0) {
      newNode.children = addDepthToTree(newNode.children, depth + 1);
    }
    return newNode;
  });
};
const newArr = ref(addDepthToTree(data));
</script>

<style lang="scss" scoped>
.material-sidebar {
  width: 260px;
  background: var(--color-neutral-2);
  border-radius: 4px;
  border: 1px solid #eee;
  .folder-head {
    line-height: 32px;
    border-bottom: 1px solid #eee;
    background-color: var(--color-neutral-1);
  }
}
</style>
