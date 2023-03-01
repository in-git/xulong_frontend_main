import { getFileName } from './../utils/reg';
import { App, defineAsyncComponent } from 'vue';

const components = import.meta.glob("../plugins/*/**.vue");
/**
 * todo: 导出所有组件
 *
 * */
export default {
    install: (app: App) => {
        for (const [key, value] of Object.entries(components)) {

            const name = getFileName(key)
            console.log('已有组件：', name);
            app.component(name, defineAsyncComponent(value as any))
        }
    }
}
