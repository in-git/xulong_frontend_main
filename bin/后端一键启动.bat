@echo off

cd %~dp0
cd ../vanv

mvn spring-boot:run -Dspring-boot.run.jvmArguments="--add-opens java.base/java.lang=ALL-UNNAMED"
pause