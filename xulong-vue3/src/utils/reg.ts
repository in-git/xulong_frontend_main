/**
 * todo: 获取文件名，不带后缀
 *
 * */
export const getFileName = (path: string) => {
    return path.replace(/(.*\/)*([^.]+).*/ig, "$2")
}