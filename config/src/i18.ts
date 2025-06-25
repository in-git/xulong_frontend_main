import en_US from 'ant-design-vue/es/locale/en_US';
import th_TH from 'ant-design-vue/es/locale/th_TH';
import zhCn from 'ant-design-vue/es/locale/zh_CN';
import { createI18n } from 'vue-i18n';
import { ExcelUtils } from './utils/file/Excel';

export const langMap: any = {
  zh: zhCn,
  en: en_US,
  th: th_TH,
};
// 创建 i18n 对象
const i18n = createI18n({
  legacy: false,
  globalInjection: true, // 全局模式，可以直接使用 $t
  locale: localStorage.getItem('lang') || 'zh',
  messages: {
    // zh,
    // en,
    // th,
  },
});
export const fetchTranslateFile = async () => {
  try {
    const jsonData = await ExcelUtils.readExcelFromUrl('/translate.xlsx');
    console.log('翻译数据加载成功:', jsonData);

    // 遍历从Excel获取的每种语言数据
    for (const lang in jsonData) {
      if (jsonData.hasOwnProperty(lang)) {
        // 获取当前语言的翻译数据
        const translations: any = jsonData[lang];

        // 如果i18n实例中已经有该语言的基础配置，则合并数据
        if (i18n.global.availableLocales.includes(lang as any)) {
          const existingMessages = i18n.global.getLocaleMessage(lang);
          i18n.global.setLocaleMessage(lang, {
            ...existingMessages,
            ...translations,
          });
        } else {
          // 如果是新语言，则直接设置
          i18n.global.setLocaleMessage(lang, translations);
          // 添加到可用语言列表
          i18n.global.availableLocales.push(lang as any);
        }
      }
    }

    console.log('翻译数据已成功集成到i18n实例');

    // 如果需要在数据加载后切换语言，可以在这里设置
    // const savedLang = localStorage.getItem('lang');
    // if (savedLang && i18n.global.availableLocales.includes(savedLang)) {
    //   i18n.global.locale.value = savedLang;
    // }
  } catch (error) {
    console.error('加载翻译文件时出错:', error);
    // 可以在这里添加错误处理逻辑，如显示错误提示
  }
};
export default i18n;
