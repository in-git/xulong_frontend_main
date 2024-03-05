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
      result.push({
        width: subWidth,
        height: subHeight,
        x: j * subWidth,
        y: i * subHeight,
      });
    }
  }

  return result;
};
