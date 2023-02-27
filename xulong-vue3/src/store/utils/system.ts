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
export const addRightNav = (item: INavType) => {
    var right = storeToRefs(systemStore()).rightNav
    right.value.push(item)
    delLeftNavById(item.id)
}
/**
 * todo: 根据ID删除左边的导航，
 *
 * */
export const delLeftNavById = (id: string) => {
    var left = storeToRefs(systemStore()).leftNav
    left.value = left.value.filter(e => {
        return e.id !== id
    })
}

/**
 * todo: 根据ID删除右边的导航
 *
 * */
export const delRightNavById = (id: string) => {
    var right = storeToRefs(systemStore()).rightNav
    right.value = right.value.filter(e => {
        return e.id !== id
    })
}