export const setItem = function (key, value) {
  localStorage.setItem(key, value);
};

export const getItem = function (key) {
  let string = localStorage.getItem(key);
  try {
    return JSON.parse(string);
  } catch (error) {
    return string;
  }
};
