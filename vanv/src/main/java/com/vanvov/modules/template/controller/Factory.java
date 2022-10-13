package com.vanvov.modules.template.controller;

public class Factory {
    static Class<?> getShape(String name) throws ClassNotFoundException {
        String className=name.substring(0,1).toUpperCase()+name.substring(1,name.length());
        return Class.forName("com.vanvov.modules.template.controller."+className);
    }
}
