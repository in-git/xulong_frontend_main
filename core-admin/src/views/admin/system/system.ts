import { getDetails } from "@/api/service/store/store";

interface PageForm {
  title: string;
  logo: string;
  theme: "light" | "dark" | undefined;
  stock: number;
}
export const storeConfig = ref<PageForm>({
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

export const getStoreConfig = async () => {
  const result = await getDetails();

  if (!result?.data) return;
  const { logo, title, theme, stock } = JSON.parse(result.data);
  storeConfig.value.logo = logo;
  storeConfig.value.stock = stock || 0;
  storeConfig.value.theme = theme || "dark";

  storeConfig.value.title = title ?? "ESL";
  document.title = title || "ESL";
};
