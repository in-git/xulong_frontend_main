import { currentShape, shapeList } from '../data/bus/shapes';
export class UndoManager {
    history: Array<any>
    index: number
    constructor() {
        this.history = []
        this.index = -1
    }
    save() {
        var record = JSON.stringify(shapeList.value)
        var isExist = this.history.findIndex(item => {
            if (record == item) {
                return true
            }
        })
        if (isExist > -1) {
            return
        } else {
            this.history.push(record)
            this.index++
        }

    }
    redo() {
        if (!this.history[this.index]) return
        if (this.index > 0) {
            this.index--
        } else if (this.index === 0) {
            shapeList.value = []
            return
        }
        shapeList.value = JSON.parse(this.history[this.index] || [])
        currentShape.value.id = ""
    }
    undo() {
        if (!this.history[this.index]) return
        if (this.index >= 50) {
            this.history.shift()
        }
        else if (this.index < this.history.length - 1) {
            this.index++
        }
        shapeList.value = JSON.parse(this.history[this.index] || [])
        currentShape.value.id = ""
    }
}

export let unredo = new UndoManager()