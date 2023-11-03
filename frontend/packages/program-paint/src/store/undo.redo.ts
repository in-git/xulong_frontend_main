// eslint-disable-next-line import/no-cycle
import { currentShape, shapeList } from '../data/bus/shapes';

export class UndoManager {
  history: Array<any>;

  index: number;

  constructor() {
    this.history = [];
    this.index = -1;
  }

  save() {
    const record = JSON.stringify(shapeList.value);
    const isExist = this.history.findIndex((item) => {
      if (record === item) {
        return true;
      }
      return null;
    });
    if (isExist < -1) {
      this.history.push(record);
      this.index += 1;
    }
  }

  redo() {
    if (!this.history[this.index]) return;
    if (this.index > 0) {
      this.index -= 1;
    } else if (this.index === 0) {
      shapeList.value = [];
      return;
    }
    shapeList.value = JSON.parse(this.history[this.index] || []);
    currentShape.value.id = '';
  }

  undo() {
    if (!this.history[this.index]) return;
    if (this.index >= 50) {
      this.history.shift();
    } else if (this.index < this.history.length - 1) {
      this.index += 1;
    }
    shapeList.value = JSON.parse(this.history[this.index] || []);
    currentShape.value.id = '';
  }
}

export const unredo = new UndoManager();
