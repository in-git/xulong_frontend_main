import Vue from "vue";
import Vuex from "vuex";
import app from "./modules/app";
import user from "./modules/user";
import tagsView from "./modules/tagsView";
import permission from "./modules/permission";
import settings from "./modules/settings";
import getters from "./getters";
import template from "./modules/template";
import templateAddon from "./modules/templateAddon";
import persistedState from "vuex-persistedstate";
import config from "./modules/config";
Vue.use(Vuex);

const store = new Vuex.Store({
  modules: {
    app,
    user,
    tagsView,
    permission,
    settings,
    template,
    templateAddon,
    config,
  },
  getters,
  plugins: [
    persistedState({
      storage: window.localStorage,
      reducer(val) {
        return val.config.config;
      },
    }),
  ],
});

export default store;
