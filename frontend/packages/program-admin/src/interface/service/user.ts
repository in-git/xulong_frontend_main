export interface IUserInfo {
    /**
 * 用户唯一标识
 */
    token: String;

    /**
     * 登录时间
     */
    loginTime: Number;

    /**
     * 过期时间
     */
    expireTime: Number;

    /**
     * 登录IP地址
     */
    ipaddr: String;

    /**
     * 登录地点
     */
    loginLocation: String;

    /**
     * 浏览器类型
     */
    browser: String;

    /**
     * 操作系统
     */
    os: String;

    /**
     * 权限列表
     */
    permissions: Set<String>;

    /**
     * 用户信息
     */
    user: ISysUser;

}

export interface ISysUser{

}