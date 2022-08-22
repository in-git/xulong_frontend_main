const state = {
  a() {
    return new Promise<void>(resolve => {
      setTimeout(() => {
        console.log('a')
        resolve()
      })
    })
  },
  b() {
    return new Promise<void>((resolve) => {
      console.log('b')
      resolve()
    })
  }
}
var arr = ['a', 'b']
async function run() {
  for (let i = 0; i < arr.length; i++) {
    await state[arr[i]]()
  }
}
run()
