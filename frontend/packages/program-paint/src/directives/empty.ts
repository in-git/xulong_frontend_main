import { App, nextTick } from "vue";
export let focus = (app: App) => {
    app.directive('your-commad', {
        beforeMount(el: HTMLElement) {
        },
    })

}