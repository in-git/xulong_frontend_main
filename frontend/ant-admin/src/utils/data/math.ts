interface Rectangle {
  x: number;
  y: number;
  width: number;
  height: number;
}

export const splitRectangle = (
  width: number,
  height: number,
  rows: number,
  columns: number,
): Rectangle[] => {
  const result = [];
  const subWidth = width / columns;
  const subHeight = height / rows;

  for (let i = 0; i < rows; i++) {
    for (let j = 0; j < columns; j++) {
      const x = j * subWidth;
      const y = i * subHeight;
      const newWidth = subWidth > width - x ? width - x : subWidth;
      const newHeight = subHeight > height - y ? height - y : subHeight;
      result.push({
        width: newWidth,
        height: newHeight,
        x: x,
        y: y,
      });
    }
  }

  return result;
};
export const intersect = (rectA: DOMRect, rectB: DOMRect) => {
  return !(
    rectB.y + rectB.height < rectA.y ||
    rectB.x > rectA.x + rectA.width ||
    rectB.y > rectA.y + rectA.height ||
    rectB.x + rectB.width < rectA.x
  );
};
export const range = (loc: number, min: number, max: number) => {
  if (loc > max) {
    return max;
  }
  if (loc < min) {
    return min;
  }
  return loc;
};
