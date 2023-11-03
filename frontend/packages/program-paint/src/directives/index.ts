import { App } from 'vue';
import { focus } from './foucs';
import { copy } from './copy';
import { draggable } from './draggable';
import { ellipsis } from './ellipsis';
import { tooltip } from './tooltip';
import { auth } from './auth';
import { noPaste } from './no-paste';
import './directives.scss';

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
