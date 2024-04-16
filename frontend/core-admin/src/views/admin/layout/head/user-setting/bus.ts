import { ref } from "vue";

export const showUserModal = ref(false);

interface PageForm {
  title: string;
  logo: string;
  theme: "light" | "dark" | undefined;
}
export const pageForm = ref<PageForm>({
  title: "",
  logo: "",
  theme: undefined
});
