import { mergeConfig } from "vite";
import eslint from "vite-plugin-eslint";
import baseConfig from "./vite.config.base";

export default mergeConfig(
  {
    server: {
      open: true,
      fs: {
        strict: true
      },
      port: 9999
    },
    plugins: [
      eslint({
        cache: false,
        include: ["src/**/*.ts", "src/**/*.vue"],
        exclude: ["node_modules"]
      })
    ]
  },
  baseConfig
);
