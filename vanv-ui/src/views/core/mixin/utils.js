export const isImage = function (str) {
  console.log(str);
  return (
    [
      "png",
      "jpg",
      "jpeg",
      "bmp",
      "gif",
      "webp",
      "psd",
      "svg",
      "tiff",
    ].findIndex((item) => {
      return item.includes(str.split(".")[1]);
    }) > -1
  );
};
