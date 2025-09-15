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

  try {
    const json = typeof result.data === "string" ? JSON.parse(result.data) : result.data;
    const { logo, title, theme, stock } = json;
    storeConfig.value.logo = logo;
    storeConfig.value.stock = stock || 0;
    storeConfig.value.theme = theme || "dark";

    storeConfig.value.title = title ?? "ESL";
    document.title = title || "ESL";
  } catch (error) {
    console.log(error, result.data);
  }
};
