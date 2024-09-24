import { createI18n } from 'vue-i18n';
import zh from '../messages/zh';

// 创建 i18n 对象
const i18n = createI18n({
  legacy: false,
  globalInjection: true, // 全局模式，可以直接使用 $t
  locale: localStorage.getItem('lang') || 'zh',
  messages: {
    zh: zh,
  },
});

export default i18n;
