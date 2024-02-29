export const getLabel = (value: string, options: any[]): string => {
  let target = '';
  options.forEach(e => {
    if (e.value === `${value}`) {
      target = e.label;
    }
  });
  return target;
};
