/*  */
/* emit工具 */
/*  */
export const $onActive = function (callback) {
    this.$bus.$on("shape-active", callback)
}
/*  */
export const $onDrag = function (callback) {
    this.$bus.$on("shape-drag", callback)
}

export const $onResize = function (callback) {
    this.$bus.$on("shape-resize", callback)
}