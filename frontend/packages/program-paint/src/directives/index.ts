import { focus } from "./foucs";
import { App } from "vue";
import { copy } from "./copy";
import { draggable } from "./draggable";
import { waves } from "./waves";
import { loading } from "./loading";
import { clickoutside } from "./clickoutside";
import { ellipsis } from "./ellipsis";
import { tooltip } from "./tooltip";
import { auth } from "./auth";
import { noPaste } from "./no-paste";
import "./directives.scss";
export default {
  install(app: App) {
    copy(app);
    draggable(app);
    waves(app);
    loading(app);
    clickoutside(app);
    focus(app);
    tooltip(app);
    ellipsis(app);
    noPaste(app);
    auth(app);
  },
};
