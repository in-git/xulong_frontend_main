
/* 
    封装post方法
    url：请求API
    DATA:请求的JSON数据
 */
function post(url, data) {
  var httpRequest = new XMLHttpRequest();
  httpRequest.open("POST", url, true);
  httpRequest.setRequestHeader("Content-type", "application/json");
  httpRequest.send(JSON.stringify(data));
  return new Promise((res) => {
    httpRequest.onreadystatechange = function () {
      if (httpRequest.readyState == 4 && httpRequest.status == 200) {
        var data = JSON.parse(httpRequest.responseText);
        /* 看下控制台是否输出“登陆反馈”，如果没有执行，则说明服务器没有反馈信息 */
        res(data);
      }
    };
  });
}
