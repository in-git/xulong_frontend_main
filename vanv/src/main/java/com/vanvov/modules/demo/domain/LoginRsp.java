package com.vanvov.modules.demo.domain;

import lombok.Data;


/**
 * 登录负责
 *
 * @author 051
 * @date 2021/06/10
 */
@Data
public class LoginRsp {

    /**
     * 组织的名字
     */
    private String orgName;

    /**
     * 令牌
     */
    private String token;

    /**
     * 用户名
     */
    private String userName;
}
