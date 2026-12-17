@echo off
echo ===================================================
echo Compiling Smart Lost and Found Management System...
echo ===================================================

if not exist bin mkdir bin

dir /s /b src\*.java > sources.txt
javac -cp "lib/*;bin" -d bin @sources.txt
del sources.txt

if %ERRORLEVEL% equ 0 (
    echo [SUCCESS] Compilation finished with 0 errors.
) else (
    echo [ERROR] Compilation failed. Please inspect errors above.
)
pause

