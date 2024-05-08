export interface AccountForm {
  username: string;
  password: string;
  remember: boolean;
  lang: 'zh' | 'en';
}

export const accountForm = ref<AccountForm>({
  username: '',
  password: '',
  remember: true,
  lang: 'zh',
});
