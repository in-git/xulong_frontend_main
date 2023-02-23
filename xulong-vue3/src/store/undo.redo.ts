import { currentShape, shapeList } from './shapes';
export class UndoManager {
    history: Array<any>
    index: number
    constructor() {
        this.history = []
        this.index = -1
    }
    save() {
        this.history.push(JSON.parse(JSON.stringify(shapeList.value)))
        this.index++
    }
    redo() {
        if (this.index >= 0) {
            this.index--
        }
        shapeList.value = this.history[this.index] || []
        currentShape.value.id=""
    }
    undo() {
        if (this.index >= 50) {
            this.history.shift()
        }
        else if (this.index < this.history.length - 1) {
            this.index++
        }
        shapeList.value = this.history[this.index]
        currentShape.value.id=""
    }
}

export let unredo = new UndoManager()