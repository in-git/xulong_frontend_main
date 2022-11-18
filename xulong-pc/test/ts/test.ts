let level = {
    level1: {
        exec() {
            console.log('level1');
        }
    },
    level2: {
        exec() {
            console.log('level2');
        }
    }
};


function alter(level) {
    this.level = level;
}