import axios from 'axios';

type Command = {
  cmd: string;
  cwd: string;
};
export const runCmd = (cmd: Command) => axios.post(`runCmd`, cmd);
