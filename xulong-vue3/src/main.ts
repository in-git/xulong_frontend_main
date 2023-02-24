import "in-less"
// import "./assets/root.scss"
// import "./assets/reset.scss"
// import "./assets/components.scss"
// import "./assets/drag.scss";
import "./assets/style/index.scss";

import "./event/index"
import "./api/service/index"

import { createApp } from 'vue'
import App from './App.vue'
import { createPinia } from "pinia";
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import directives from "./directives/index"
import MyComponents from "./components/index"


const pinia = createPinia()
var app = createApp(App)
pinia.use(piniaPluginPersistedstate);

app.use(MyComponents)
app.use(directives)
app.use(pinia);
app.mount('#app')
