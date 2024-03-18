chcp 65001
@echo off

cd ../vanv/epts
mvn package -Dmaven.test.skip=true -Pwindows -Dxjar.password=SUNLUX2023

pause