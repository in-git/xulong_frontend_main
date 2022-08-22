
/* DOM相关操作 */
export const createStyle = (code) => {
    var style = document.createElement('style');
    //for Chrome Firefox Opera Safari
    style.appendChild(document.createTextNode(code));
    //for IE
    //style.styleSheet.cssText = code;
    var head = document.getElementsByTagName('head')[0];
    head.appendChild(style);
}

/*  let date = new Date()
    dateFormat("YYYY-mm-dd HH:MM", date)
 */
export const dateFormat = function (fmt, date) {
    let ret;
    const opt = {
        "Y+": date.getFullYear().toString(),        // 年
        "m+": (date.getMonth() + 1).toString(),     // 月
        "d+": date.getDate().toString(),            // 日
        "H+": date.getHours().toString(),           // 时
        "M+": date.getMinutes().toString(),         // 分
        "S+": date.getSeconds().toString()          // 秒
    };
    for (let k in opt) {
        ret = new RegExp("(" + k + ")").exec(fmt);
        if (ret) {
            fmt = fmt.replace(ret[1], (ret[1].length == 1) ? (opt[k]) : (opt[k].padStart(ret[1].length, "0")))
        };
    };
    return fmt;
}
/**************************
   1.file:File类型
   2.callback:传入一个函数接受
***************************/

export const imageToBase64 = function (file) {
    var reader = new FileReader()
    reader.readAsDataURL(file)
    return new Promise(res => {
        reader.onload = () => {
            res(reader.result)
        }
    }, rej => {
        reader.onerror = function (error) {
            rej(error)
        }
    })
}


export function downloadFile(fileName, content) {
    // 定义触发事件的DOM
    var aLink = document.createElement('a');
    // 定义BLOB对象，声明文件内容
    var blob = new Blob([content]);
    // 判定平台
    var isMac = navigator.userAgent.indexOf('Mac OS') > -1;
    // 定义事件对象
    var evt = document.createEvent(isMac ? "MouseEvents" : "HTMLEvents");
    // 初始化事件
    aLink.download = fileName;
    // 根据上面定义的 BLOB 对象创建文件 dataURL
    aLink.href = URL.createObjectURL(blob);
    // 触发事件下载
    aLink.click();
}

export const bantchImport = (path) => {
    const files = require.context(path, false, /\.vue$/);
    const modules = {};
    files.keys().forEach((key) => {
        const name = path.basename(key, ".vue");
        modules[name] = files(key).default || files(key);
    });
}
export function removeDashBorder() {
    this.$nextTick(() => {
        var dataType = document.querySelectorAll('[data-type]');
        dataType.forEach(node => {
            node.style.borderStyle = 'none';
        })

    })
}

export const getBrowserType = function () {
    const explorer = window.navigator.userAgent
    if (explorer.indexOf("MSIE") >= 0) {
        console.log("IE")  //判断是否为IE浏览器
        return "IE"
    } else if (explorer.indexOf("Firefox") >= 0) {
        return "Firefox"
    } else if (explorer.indexOf("Chrome") >= 0) {
        return "Chrome"
    }
}

export const getDPI = function () {
    const div = document.createElement('div')
    div.style.cssText = 'height: 1in; left: -100%; position: absolute; top: -100%; width: 1in;'
    document.body.appendChild(div)
    const devicePixelRatio = window.devicePixelRatio || 1,
        dpi = div.offsetWidth * devicePixelRatio;
    return dpi
}
export function base64ToBlob(code) {
    let contentType = code.split(':')[1];
    let raw = window.atob(code);
    let rawLength = raw.length;
    let uInt8Array = new Uint8Array(rawLength);
    for (let i = 0; i < rawLength; ++i) {
        uInt8Array[i] = raw.charCodeAt(i);
    }
    return new Blob([uInt8Array], { type: contentType });
}