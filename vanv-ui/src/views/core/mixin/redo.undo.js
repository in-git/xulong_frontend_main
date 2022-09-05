"use strict";

const ACTIONS_TO_KEEP = 50;
const status = {
  canUndo: false,
  canRedo: false,
};

const actionTracker = {
  list: [],
  _pointer: -1,
  get index() {
    return this._pointer;
  },
  set index(val) {
    this._pointer = val;
    status.canUndo = this.index >= 0;
    status.canRedo = this.index < this.list.length - 1;
  },
  add(action) {
    this.list.splice(this.index + 1);
    this.list.push(action);
    // console.log(this.list);
    this.index++;
    if (this.index >= ACTIONS_TO_KEEP) {
      this.list.shift();
      this.index--;
    }

    return action.execute(action.value);
  },
  undo() {
    const action = this.list[this.index];
    this.index--;
    // console.log(action.value);
    return action.undo(action.value);
  },
  redo() {
    const action = this.list[this.index + 1];
    this.index++;
    return action.execute(action.value);
  },
  get getList() {
    return this.list;
  },
};

const undoRedoManager = {
  status,
  get canUndo() {
    return status.canUndo;
  },
  get canRedo() {
    return status.canRedo;
  },
  execute: (execute, undo, value) => {
    return actionTracker.add({ execute, undo, value });
  },
  undo: () => {
    if (status.canUndo) return actionTracker.undo();
  },
  redo: () => {
    if (status.canRedo) return actionTracker.redo();
  },
  getList: () => {
    return actionTracker.getList;
  },
};

module.exports = undoRedoManager;
module.exports.default = undoRedoManager;
