@rem Gradle start-up script untuk Windows.

@echo off
set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
set APP_HOME=%DIRNAME%
set CLASSPATH=%APP_HOME%\gradle\wrapper\gradle-wrapper.jar

if defined JAVA_HOME goto findJavaFromJavaHome
set JAVA_EXE=java.exe
goto execute

:findJavaFromJavaHome
set JAVA_EXE=%JAVA_HOME%\bin\java.exe

:execute
if not exist "%JAVA_EXE%" (
  echo ERROR: JAVA_HOME tidak valid atau 'java' tidak ditemukan.
  echo Pasang JDK 17 lalu set JAVA_HOME, atau gunakan Android Studio.
  exit /b 1
)

"%JAVA_EXE%" %JAVA_OPTS% -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
