package com.vanvov.modules.template.controller;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MyShape extends ShapeObject {
    /*画图形的方法*/
    public void draw() throws ClassNotFoundException, InstantiationException, IllegalAccessException {
        String type = getType();
        System.out.println("画图++++++++++写字+输出");
        Class<?> shape = Factory.getShape(type);
        MyShape shapes = (MyShape) shape.newInstance();
        shapes.setH(getH());
        shapes.setType(getType());
        shapes.setW(getW());
        shapes.setX(getX());
        shapes.setY(getY());
        shapes.draw();
        output();
    }

    /*输出图形*/
    public void output() {
        System.out.println("将生成好的图片输出到前端");
    }
}
