/**
 * todo: 获取文件名，不带后缀
 *
 * */
export const getFileName = (path: string) => {
    return path.replace(/(.*\/)*([^.]+).*/ig, "$2")
}



export function verifySuffix(fileName: string) {
    var suffix = `(bmp|jpg|png|tif|gif|pcx|tga|exif|fpx|svg|psd|cdr|pcd|dxf|ufo|eps|ai|raw|WMF|webp|jpeg)`
    var regular = new RegExp(`.*\.${suffix}`)
    return regular.test(fileName)
}
