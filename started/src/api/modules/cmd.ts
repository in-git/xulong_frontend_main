import axios from 'axios';

export const runCmd = (cmd: string) => axios.post(`runCmd`, { cmd });
