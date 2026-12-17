@echo off
echo ===================================================
echo Initializing MySQL Database: lost_found_db...
echo ===================================================

"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -pSiri-25r11a62e6 < db\schema.sql

if %ERRORLEVEL% equ 0 (
    echo [SUCCESS] Database lost_found_db created and populated successfully!
) else (
    echo [NOTE] If path or password differed, run the SQL script via MySQL Workbench or command line.
)
pause

