import { getById, setById } from "./store";

export function bold() {
  if (this.active.class === "text") {
    var item = getById.call(this, this.id)
    setById.call(this, this.id, {
      bold: !item.bold,
    });
  }
}
export function underline(){

}