export const colorList = [
  {
    text: '红',
    value: 'red',
    display: 'red'
  },
  {
    text: '黑',
    value: 'black',
    display: '#2b2d42'
  },
  {
    text: '白',
    value: 'white',
    display: '#eee'
  },
  {
    text: '透明',
    value: 'transparent',
    display: 'transparent'
  }
]
/* 通过value 来获取一个颜色的对象 */
export function getColorItemByValue(value) {
  return colorList.find((item) => {
    if (item.value === value) {
      return item
    }
  })
}
/* ******* 边框  ******* */
/* 是否具有边框 */
export const booleanList = [
  {
    text: '是',
    value: true
  },
  {
    text: '否',
    value: false
  }
]
export function getBorderStateByValue(value) {
  return booleanList.find((item) => {
    if (item.value === value) {
      return item
    }
  })
}
