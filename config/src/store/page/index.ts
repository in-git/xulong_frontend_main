interface Page {
  lang: string;
}
const usePageStore = defineStore('user', {
  state: (): Page => ({
    lang: 'zh',
  }),
  persist: true,
});

export default usePageStore;
