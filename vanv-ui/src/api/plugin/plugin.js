export function verifyBarCode(data) {
    return request({
      url: "/goods/goods/verifyBarCode",
      method: "post",
      data,
    });
  }
  