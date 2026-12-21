@echo off
setlocal
set GRADLE_VERSION=8.14.3
set BASE_DIR=%~dp0
set DIST_DIR=%USERPROFILE%\.gradle\wrapper\dists\gragevisuals-gradle-%GRADLE_VERSION%
set GRADLE=%DIST_DIR%\gradle-%GRADLE_VERSION%\bin\gradle.bat
if not exist "%GRADLE%" (
  if not exist "%DIST_DIR%" mkdir "%DIST_DIR%"
  powershell -NoProfile -Command "Invoke-WebRequest -Uri https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip -OutFile '%DIST_DIR%\gradle.zip'; Expand-Archive -Force '%DIST_DIR%\gradle.zip' '%DIST_DIR%'; Remove-Item '%DIST_DIR%\gradle.zip'"
)
call "%GRADLE%" -p "%BASE_DIR%" %*
