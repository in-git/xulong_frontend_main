"use strict";
var level = {
    level1: {
        exec: function () {
            console.log('level1');
        }
    },
    level2: {
        exec: function () {
            console.log('level2');
        }
    }
};
function alter(level) {
    this.level = level;
}
