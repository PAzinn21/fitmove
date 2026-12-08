@echo off
setlocal
pushd "%~dp0" || exit /b 1
where java >nul 2>nul
if errorlevel 1 (
    echo O Windows nao encontrou o Java. Instale o JDK 17 e abra este arquivo novamente.
    pause
    popd
    exit /b 1
)
java -jar "FitMove.jar"
set "FITMOVE_RESULTADO=%ERRORLEVEL%"
if not "%FITMOVE_RESULTADO%"=="0" (
    echo Confira se o Java 17 ou superior esta instalado e se FitMove.jar esta nesta pasta.
    pause
)
popd
exit /b %FITMOVE_RESULTADO%
