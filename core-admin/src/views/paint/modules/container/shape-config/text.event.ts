import { allowPaste } from "@/data/bus/stage";
import { IShapeProps } from "@/interface/shape/IShape";
import { filterBoolean } from "@/utils/utils";
import { CSSProperties } from "vue";

/**
 * 注释: 字体组件失焦触发
 *
 * */
export const onTextBlur = (item: IShapeProps) => {
  item.edit = false;
};

/**
 * 注释: 字体样式
 *
 * */
export const getTextStyle = (item: IShapeProps): CSSProperties => {
  return {
    backgroundColor: item.bgcolor,
    fontSize: `${item.fontSize}px`,
    color: item.textColor,
    // lineHeight: item.lineHeight + "px",
    overflow: filterBoolean(item.overflow, "hidden"),
    whiteSpace: `${item.wrap}`,
    fontStyle: item.fontStyle,
    fontWeight: item.bold ? 600 : 400,
    textDecoration: item.decoration,
    verticalAlign: item.verticalAlign,
    letterSpacing: `${item.letterSpacing}px`,
    wordSpacing: `${item.wordSpacing}px`,
    wordBreak: !item.wordWrap ? "break-all" : "normal",
    fontFamily: item.fontFamily,
    border: item.hasBorder ? `1px solid ${item.borderColor} !important` : "none"
  };
};

/**
 * 注释: 当文本聚焦，禁止框选
 *
 * */
export const onDblClick = (item: IShapeProps) => {
  item.edit = true;
};

/**
 * 注释: 文本聚焦的时候触发
 *
 * */
export const onTextFocus = (item: IShapeProps) => {
  // item.resizable = false;
  allowPaste.value = false;
};
