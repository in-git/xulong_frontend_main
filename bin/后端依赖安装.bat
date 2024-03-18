chcp 65001
@echo off

cd ../vanv
mvn clean install -Dmaven.test.skip=true -Ptest -Dxjar.password=SUNLUX2023