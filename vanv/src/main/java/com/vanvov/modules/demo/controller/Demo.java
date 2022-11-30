package com.vanvov.modules.demo.controller;

import com.vanvov.common.annotation.PackData;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/29 9:49
 * @description:
 */


@RestController
@RequestMapping("/demo")
public class Demo {

    @PackData
    public Object imageToUrl(MultipartFile file) {

        return "NULL";
    }
}
