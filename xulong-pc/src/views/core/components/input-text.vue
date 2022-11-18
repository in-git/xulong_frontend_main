<template>
  <div class="flex _input_text_ align-center">
    <label class="text-nowrap text-gray text-center" v-text="title"></label>
    <input type="text" @input="change" :value="value" :disabled="disabled" />
  </div>
</template>

<script>
import { setById } from "../mixin/store";
export default {
  props: {
    title: {
      type: String,
    },
    value: [String, Number],
    disabled: {
      type: Boolean,
    },
    attr: {
      type: String,
    },
    id: {},
  },
  data() {
    return {};
  },
  methods: {
    change(value) {
      setById.call(this, this.id, {
        [this.attr]: parseInt(value.target.value),
      });
    },
  },
};
</script>

<style lang="scss" scoped>
._input_text_ {
  column-gap: 10px;
}
input {
  border: none;
  outline: none;
  border-bottom: 1px solid #eee;
  width: 50px;
  text-align: center;
  caret-color: #666;
  color: #666;
  padding: 0;
}
label {
  width: 40px;
  font-weight: 100;
}
</style>