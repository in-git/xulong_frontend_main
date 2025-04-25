export const showUserModal = ref(false);

interface PageForm {
  title: string;
  logo: string;
  theme: "light" | "dark" | undefined;
  stock: number;
}
export const pageForm = ref<PageForm>({
  title: "",
  logo: "",
  theme: "dark",
  stock: 0
});
export const themeOptions = [
  {
    label: "黑暗",
    value: "dark"
  },
  {
    label: "亮色",
    value: "light"
  }
];
