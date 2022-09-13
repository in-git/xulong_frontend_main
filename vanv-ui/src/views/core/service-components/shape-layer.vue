<template>
  <div>
    <ul v-if="templateList.length > 0">
      <li class="px-2 py-3 mb-2" v-for="(item, k) in templateList" :key="k">
        {{ item.desc }} {{item.z}}
      </li>
    </ul>
    <div v-else>
      <empty />
    </div>
  </div>
</template>

<script>
import { mapGetters } from "vuex";
import empty from "../components/empty.vue";

export default {
  components: { empty },
  computed: {
    ...mapGetters(["templateList"]),
  },
};
</script>

<style lang="scss" scoped>
li {
  background-color: #f8f8f8;
  border-radius: 5px;
}
</style>