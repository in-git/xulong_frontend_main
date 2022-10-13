package com.vanvov.modules.template.controller;

import lombok.Data;

@Data
public class Rect extends MyShape{
    @Override
    public void draw() {
        System.out.println("=========画出"+getType()+"==========");
        System.out.println("画出宽度"+getW());
        System.out.println("画出高度"+getH());
        System.out.println("坐标x"+getX());
        System.out.println("坐标y"+getY());
        System.out.println("画出背景"+getBgcolor());
        System.out.println("=========画出==========");
    }
}
