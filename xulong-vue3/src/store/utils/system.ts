import { INavType } from '@/interface/component/ITabbar'
import { storeToRefs } from 'pinia'
import { systemStore } from '../modules/system'
/**
 * todo: 获取左边的导航
 *
 * */
export const getLeftNav = () => {
    return storeToRefs(systemStore()).leftNav.value
}
/**
 * todo: 获取右边的导航
 *
 * */
export const getRightNav = () => {
    return storeToRefs(systemStore()).rightNav.value
}

/**
 * todo: 从左边拖拽到右边的行为
 *
 * */
export const addRightNav = (item: INavType) => {
    var right = storeToRefs(systemStore()).rightNav
    var canDelete = delLeftNavById(item.id)
    if (canDelete) {
        right.value.push(item)
    }
    /* 切换组件，将当前组件设为默认状态 */
}

/**
 * todo: 从右边拖拽到左边的行为
 *
 * */
export const addLeftNav = (item: INavType) => {
    var left = storeToRefs(systemStore()).leftNav
    var canDelete = delRightNavById(item.id)
    if (canDelete) {
        left.value.push(item)
    }
}
/**
 * todo: 根据ID删除左边的导航，
 *
 * */
export const delLeftNavById = (id: string) => {
    var left = storeToRefs(systemStore()).leftNav
    /* 如果小于一个不准删除 */
    if (left.value.length == 1) return false
    left.value = left.value.filter(e => {
        return e.id !== id
    })
    return true
}

/**
 * todo: 根据ID删除右边的导航
 *
 * */
export const delRightNavById = (id: string) => {
    var right = storeToRefs(systemStore()).rightNav
    if (right.value.length == 1) return false
    right.value = right.value.filter(e => {
        return e.id !== id
    })
    return true
}