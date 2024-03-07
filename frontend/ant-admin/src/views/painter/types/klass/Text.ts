import { COLOR } from '../enum';
import type { DraggableProps } from '../types';
import { Shape } from './BaseShape';

export class Text extends Shape {
  text: string = '';

  backgroundColor: COLOR = COLOR.WHITE;

  /* 字体大小 */
  fontSize: number = 12;

  fontFamily: string = '';

  /* 转换成阿拉伯文 */
  arabic: boolean = false;

  /* 字体颜色 */
  textColor: COLOR = COLOR.BLACK;

  /* 是否可编辑，初始化为true方便用户输入 */
  edit: boolean = false;

  /* 行高 */
  lineHeight: number = 16;

  /* 超出隐藏 */
  overflow: boolean = true;

  /* 是否换行 */
  wrap: 'break-spaces' | 'normal' | 'pre' | 'pre-line' | 'pre-wrap' | 'nowrap' = 'nowrap';

  /* 是否加粗 */
  bold: boolean = false;

  /* 文本位置 */
  textPosition:
    | 'flex-q'
    | 'flex-s'
    | 'flex-w'
    | 'flex-e'
    | 'flex-a'
    | 'flex-s'
    | 'flex-d'
    | 'flex-z'
    | 'flex-x'
    | 'flex-c' = 'flex-q';

  /* 装饰线 */
  decoration: 'dashed' | 'dotted' | 'line-through' | 'overline' | 'underline' | 'wavy' | 'none' =
    'none';

  /* 倾斜 */
  fontStyle: 'italic' | 'normal' | 'oblique' = 'normal';

  /* 垂直对齐 */
  verticalAlign: 'baseline' | 'bottom' | 'middle' | 'sub' | 'text-bottom' | 'top' = 'middle';

  /* 单词间距 */
  letterSpacing: number = 0;

  /* 单词是否折断 */
  wordBreak: boolean = false;

  /* 单词的间距 */
  wordSpacing: number = 0;
  color: COLOR = COLOR.WHITE;

  constructor(config?: Partial<Text>) {
    super(config);
    this.type = 'text';
    this.w = 80;
    this.h = 20;

    this.backgroundColor = COLOR.WHITE;
    this.color = COLOR.BLACK;
    for (const key in config) {
      if (config[key]) {
        this[key] = config[key];
      }
    }
  }
}
/* 动态条形码 */
export class DText extends Text {
  constructor(config?: Partial<DraggableProps>) {
    super(config);
    this.type = 'd-text';
    if (config) {
      this.text = `{{${config.text}}}`;
    }
  }
}
