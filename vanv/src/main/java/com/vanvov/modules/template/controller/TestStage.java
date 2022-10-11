package com.vanvov.modules.template.controller;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

@Data
public class TestStage {
    @Valid
     Stage stage;
    @Data
    class Stage{

        @NotBlank(message = "name不能为空字符串")
        @ApiModelProperty("模板名称")
        String name;
        String deviceColor;
        Integer w;
        Integer h;
        Integer scale;
    }
}
