// eslint-disable-next-line import/prefer-default-export
export const toCamelCase = (str: string): string => {
  return str.replace(/[-_](\w)/g, (_, c) => c.toUpperCase());
};
