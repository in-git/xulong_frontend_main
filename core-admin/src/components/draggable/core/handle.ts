import { type HandleType } from './types'

export const diagonalSize: HandleType[] = [
  'resize-br',
  'resize-bl',
  'resize-tr',
  'resize-tl',
]
export const resizeHandles: HandleType[] = [
  'resize-mr',
  'resize-mb',
  'resize-ml',
  'resize-mt',
]

export const rotationHandles: HandleType[] = [
  'rotation-tl',
  'rotation-tr',
  'rotation-br',
  'rotation-bl',
]
export enum HandleState {
  NO_RESIZE = 'no-resize',
  NO_ROTATE = 'no-rotate',
  NO_DRAG = 'no-drag',
}
