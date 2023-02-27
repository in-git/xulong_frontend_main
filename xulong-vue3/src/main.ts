import "in-less"
import "./assets/style/index.scss";

import "./event/index"
import "./api/service/index"

import { createApp } from 'vue'
import App from './App.vue'
import { createPinia } from "pinia";
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import directives from "./directives/index"
import MyComponents from "./components/index"
import { globalWarning } from './modules/plugin/bus';

const pinia = createPinia()
var app = createApp(App)
app.config.errorHandler=(err:any)=>{
    console.log(err);
    globalWarning(true,err.toString())
}
pinia.use(piniaPluginPersistedstate);

app.use(MyComponents)
app.use(directives)
app.use(pinia);
app.mount('#app')
