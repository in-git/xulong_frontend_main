package com.vanvov.modules.template.controller;

import lombok.Data;

@Data
public abstract class ShapeObject {
    private Integer x;
    private Integer y;
    private Integer w;
    private Integer h;
    private String type;
    private String bgcolor;

    //    每个子类必须实现画图的方法
    abstract void draw() throws ClassNotFoundException, InstantiationException, IllegalAccessException;
}
