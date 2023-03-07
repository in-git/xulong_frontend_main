import { App } from 'vue';
import { copy } from './copy';
import { clickoutside } from './clickoutside';
import { draggable, dragBox } from './draggable';
export default {
    install(app: App) {
        copy(app)
        draggable(app)
        dragBox(app)
        clickoutside(app)
    }
}