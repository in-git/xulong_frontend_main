import { ref } from "vue";
import { AppCarousel } from "@/api/service/carousel/carousel";

export const showForm = ref(false);

const formObj: AppCarousel = {
  id: null,
  picture: null,
  link: null,
  linkTarget: null,
  beginTime: null,
  endTime: null,
  enable: null,
  sort: null
};
export const form = ref<AppCarousel>({
  ...formObj
});

export const resetForm = () => {
  form.value = {
    ...formObj
  };
};
