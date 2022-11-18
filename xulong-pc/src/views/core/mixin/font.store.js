import { setById } from "./store";
import { getById } from "./store.utils";

export function bold() {
  var item = getById.call(this, this.id);
  setById.call(this, this.id, {
    bold: !item.bold,
  });
}
export function setDecoration(type) {
  console.log(type);
  setById.call(this, this.id, {
    decoration: type,
  });
}
export function setFontStyle() {
  var item = getById.call(this, this.id);
  if (item.fontStyle === "normal") {
    setById.call(this, this.id, {
      fontStyle: "italic",
    });
  } else {
    setById.call(this, this.id, {
      fontStyle: "normal",
    });
  }
}
