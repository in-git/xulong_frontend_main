/**
 * todo: 获取文件名，不带后缀
 *
 * */
export const getFileName = (path: string) => {
    return path.replace(/(.*\/)*([^.]+).*/ig, "$2")
}



export function isImage(fileName: string) {
    var suffix = `(bmp|jpg|png|tif|gif|pcx|tga|exif|fpx|svg|psd|cdr|pcd|dxf|ufo|eps|ai|raw|WMF|webp|jpeg)`
    var regular = new RegExp(`.*\.${suffix}`)
    return regular.test(fileName)
}


export function isMp4(fileName: string) {
    var suffix = `(avi|wmv|mpeg|mp4|m4v|mov|asf|flv|f4v|rmvb|rm|3gp|vob)`
    var regular = new RegExp(`.*\.${suffix}`)
    return regular.test(fileName)
}


export function camelToUnderline(str:string) {
    return str.replace(/([A-Z])/g, "_$1").toLowerCase();
  }