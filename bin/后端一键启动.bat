chcp 65001
@echo off

cd %~dp0
cd ../vanv

mvn spring-boot:run -Dspring-boot.run.jvmArguments="--add-opens java.base/java.lang=ALL-UNNAMED --add-opens=java.base/sun.reflect.annotation=ALL-UNNAMED" -Ptest
pause
