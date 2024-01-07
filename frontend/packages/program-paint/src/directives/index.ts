import { App } from 'vue';
import { auth } from './auth';
import { copy } from './copy';
import './directives.scss';
import { draggable } from './draggable';
import { ellipsis } from './ellipsis';
import { focus } from './focus';
import { noPaste } from './no-paste';
import { tooltip } from './tooltip';

export default {
  install(app: App) {
    copy(app);
    draggable(app);
    focus(app);
    tooltip(app);
    ellipsis(app);
    noPaste(app);
    auth(app);
  },
};
