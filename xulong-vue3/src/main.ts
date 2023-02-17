import { createApp } from 'vue'
import App from './App.vue'
var app = createApp(App)
import "in-less"
import "./assets/root.scss"
import "./assets/reset.scss"
import "./assets/components.scss"
import "bootstrap-icons/font/bootstrap-icons.css"
import "./event/event.shapes"
import XComponents from "./components/index"
app.use(XComponents)
app.mount('#app')
