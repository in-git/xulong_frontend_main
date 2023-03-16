import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
const routes: Array<RouteRecordRaw> = [
    { path: '/paint', name: 'paint', component:()=>import('../views/paint/layout/ContainerVue.vue') },
    {
        path: "/", name: "home", component:()=> import("../views/admin/index.vue")
    }
]
const router = createRouter({
    history: createWebHistory(),
    routes
})

export default router
