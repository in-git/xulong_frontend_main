package com.vanvov.modules.demo.domain;

import lombok.Data;

/**
 * 登录请求
 *
 * @author 051
 * @description:
 * @author: Mao
 * @create: 2021-06-08 17:52
 * @date 2021/06/10
 */
@Data
public class LoginReq {

    /**
     * 用户名
     */
    private String userName;

    /**
     * 密码
     */
    private String password;
}
