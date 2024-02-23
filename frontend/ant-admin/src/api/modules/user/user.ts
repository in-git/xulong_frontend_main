import axios from 'axios';

interface Login {
  expire: number;
  type: string;
  token: string;
}

export const login = (account: Account) => {
  return axios.post<Login>(`/login`, account);
};
