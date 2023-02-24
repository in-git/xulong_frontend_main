import { createApp } from 'vue'
import App from './App.vue'
var app = createApp(App)
import "in-less"
import "./assets/root.scss"
import "./assets/reset.scss"
import "./assets/components.scss"
import "bootstrap-icons/font/bootstrap-icons.css"
import "./event/index"
import "./api/service/index"

import directives from "./directives/index"
import MyComponents from "./components/index"
app.use(MyComponents)
app.use(directives)
app.mount('#app')
