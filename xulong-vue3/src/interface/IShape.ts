export enum ShapeTypeEnum {
    rect = "rect"
}
export interface IShape {
    type: ShapeTypeEnum,
    title: string,
    w: number,
    h: number,
    x: number,
    y: number
}