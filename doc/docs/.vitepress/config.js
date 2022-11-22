import { defineConfig } from "vitepress";

export default defineConfig({
  // 全局设置
  lang: "zh-CH",
  lastUpdated: true,
  markdown: {
    theme: "material-palenight",
    lineNumbers: true,
  },
  title: "旭龙软件",
  // 主题配置
  themeConfig: {
    // 顶部导航栏设置：左侧
    logo: "/logo.jpg",
    siteTitle: "旭龙软件",
    // 顶部导航栏设置：右侧
    nav: [
      // {
      //   text: "前端",
      //   items: [
      //     // 单一菜单
      //     // {text: 'JavaScript', link: '/01FE/JavaScript', activeMatch: '/01FE/'},
      //     // 下拉菜单
      //     {
      //       items: [
      //         { text: "JavaScript", link: "/01FE/JavaScript" },
      //         { text: "TypeScript", link: "/01FE/TypeScript" },
      //         { text: "Vue", link: "/01FE/Vue" },
      //         { text: "React", link: "/01FE/React" },
      //         { text: "工程化", link: "/01FE/Engineering" },
      //       ],
      //     },
      //   ],
      // },
    ],
    // 侧边栏配置
    sidebar: [
      {
        text: "起始页",
        items: [{ text: "起始页", link: "/start" }],
      },
      {
        text: "账号管理",
        items: [
          { text: "账号管理", link: "/account" },
          { text: "可用账号名", link: "/username" },
        ],
      },
      {
        text: "快捷键",
        items: [{ text: "快捷键", link: "/hotkey" }],
      },
    ],
    // sidebar: {
    //   '/01FE/': [
    //   	{
    //   		items: [
    //   			{ text: 'JavaScript', link: '/01FE/JavaScript', activeMatch: '/01FE/' },
    //   			{ text: 'TypeScript', link: '/01FE/TypeScript' },
    //   			{ text: 'Vue', link: '/01FE/Vue' },
    //   			{ text: 'React', link: '/01FE/React' },
    //   			{ text: '工程化', link: '/01FE/Engineering' },
    //   		]
    //   	},
    //   ]
    // },
    // 页脚
    footer: {
      message: "Released under the MIT License.",
      copyright: "Copyright ©",
    },
  },
});
