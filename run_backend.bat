@echo off
chcp 65001 >nul
cd /d "%~dp0backend"
if "%GEMINI_API_KEY%"=="" (
  set /p GEMINI_API_KEY=Dan API key Gemini moi vao day roi nhan Enter: 
)
call gradlew.bat bootRun
pause
