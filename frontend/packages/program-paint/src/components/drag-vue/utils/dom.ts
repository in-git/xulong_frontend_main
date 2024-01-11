export const addEvent = (el: any, event: any, handler: any) => {
  if (!el) {
    return;
  }
  if (el.attachEvent) {
    el.attachEvent(`on${event}`, handler);
  } else if (el.addEventListener) {
    el.addEventListener(event, handler, true);
  } else {
    // eslint-disable-next-line no-param-reassign
    el[`on${event}`] = handler;
  }
};

/**
 * Return the parent [width, height]
 *
 * @param el - child element
 * @param hasParent - if should have a parent
 * @returns {number[]|*[]}
 */
export function getParentSize(el: any, hasParent: any) {
  if (hasParent) {
    const domRect = el.parentNode.getBoundingClientRect();
    return [domRect.width, domRect.height];
  }
  return [null, null];
}

export function isFunction(func: any) {
  return (
    typeof func === 'function' ||
    Object.prototype.toString.call(func) === '[object Function]'
  );
}
export function computeWidth(parentWidth: any, left: any, right: any) {
  return parentWidth - left - right;
}

export function computeHeight(parentHeight: any, top: any, bottom: any) {
  return parentHeight - top - bottom;
}
export function matchesSelectorToParentElements(
  el: any,
  selector: any,
  baseNode: any
) {
  let node = el;
  const matchesSelectorFunc: any = [
    'matches',
    'webkitMatchesSelector',
    'mozMatchesSelector',
    'msMatchesSelector',
    'oMatchesSelector',
  ].find((func) => isFunction(node[func]));

  if (!isFunction(node[matchesSelectorFunc])) return false;

  do {
    if (node[matchesSelectorFunc](selector)) return true;
    if (node === baseNode) return false;
    node = node.parentNode;
  } while (node);
  return false;
}
export const removeEvent = (el: any, event: any, handler: any) => {
  if (!el) {
    return;
  }
  if (el.detachEvent) {
    el.detachEvent(`on${event}`, handler);
  } else if (el.removeEventListener) {
    el.removeEventListener(event, handler, true);
  } else {
    // eslint-disable-next-line no-param-reassign
    el[`on${event}`] = null;
  }
};
export const getBoundSize = (children: any) => {
  let h: any = 0;
  let w: any = 0;
  // eslint-disable-next-line prefer-destructuring
  Array.from(children).forEach((child: any) => {
    w = Math.max(w, child.clientWidth);
    h += child.clientHeight;
  });
  return [parseFloat(w), parseFloat(h)];
};
export const getComputedSize = ($el: any) => {
  const style = window.getComputedStyle($el);
  return [
    parseFloat(style.getPropertyValue('width')),
    parseFloat(style.getPropertyValue('height')),
  ];
};
