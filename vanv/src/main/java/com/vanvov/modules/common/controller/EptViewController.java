package com.vanvov.modules.common.controller;

import com.vanvov.common.core.domain.model.LoginUser;
import com.vanvov.framework.web.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/5/22
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Controller
@RequestMapping("/v2/sys/view")
public class EptViewController {
    private final TokenService tokenService;

    @GetMapping("redirect")
    public void redirect(HttpServletRequest request, HttpServletResponse response) throws IOException {

        LoginUser user = tokenService.getLoginUser(request);

        response.sendRedirect("http://www.baidu.com?token=" + user.getToken());
    }

}