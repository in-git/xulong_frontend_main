import unusedImports from "eslint-plugin-unused-imports";
module.exports = {
  plugins: {
    "unused-imports": unusedImports
  },
  extends: ["./.eslintrc-auto-import.json"],
  rules: {
    "no-unused-vars": "off", // or "@typescript-eslint/no-unused-vars": "off",
    "unused-imports/no-unused-imports": "error",
    "unused-imports/no-unused-vars": [
      "warn",
      {
        vars: "all",
        varsIgnorePattern: "^_",
        args: "after-used",
        argsIgnorePattern: "^_"
      }
    ]
  }
};
