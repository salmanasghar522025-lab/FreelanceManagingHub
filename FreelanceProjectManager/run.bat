@echo off
if not exist bin mkdir bin
javac -d bin src\com\freelance\exception\*.java src\com\freelance\service\*.java src\com\freelance\model\*.java src\com\freelance\util\*.java src\com\freelance\ui\*.java src\com\freelance\Main.java
if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b %errorlevel%
)
java -cp bin com.freelance.Main
