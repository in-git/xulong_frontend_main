import { App } from "vue";
import { auth } from "./auth";
import { copy } from "./copy";
import "./directives.scss";
import { draggable } from "./draggable";
import { focus } from "./focus";
import { noPaste } from "./no-paste";

export default {
  install(app: App) {
    copy(app);
    draggable(app);
    focus(app);
    noPaste(app);
    auth(app);
  }
};
