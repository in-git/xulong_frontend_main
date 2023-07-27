import { getFileName } from './../utils/reg';
import { App, defineAsyncComponent } from 'vue';

const components = import.meta.glob("../plugins/*/**.vue");
/**
 * 注释: 导出所有组件
 *
 * */
export default {
    install: (app: App) => {
        for (const [key, value] of Object.entries(components)) {
            const name = getFileName(key)
            app.component(name, defineAsyncComponent(value as any))
        }
    }
}
