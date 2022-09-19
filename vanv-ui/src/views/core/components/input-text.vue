<template>
  <div class="flex _input_text_ align-center">
    <label class="text-nowrap text-gray text-center" v-text="title"></label>
    <input
      type="text"
      @input="$emit('input', $event.target.value)"
      :value="value"
    />
  </div>
</template>

<script>
export default {
  props: {
    title: {
      type: String,
    },
    value: [String, Number],
  },
  data() {
    return {};
  },
  methods: {
    change(value) {
      this.$emit("update:value", value.data);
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
}
label {
  width: 40px;
}
</style>