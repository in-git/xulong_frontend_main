const state = {
  status: {
    undo: false,
    redo: false,
  },
};
const mutations = {
  setUndo(state, value) {
    state.status.undo = value;
  },
  setRedo(state, value) {
    state.status.redo = value;
  },
  
};


export default {
  namespaced: true,
  state,
  mutations,
};
