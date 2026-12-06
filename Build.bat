@echo off
cd /d "%~dp0"
if not exist classes mkdir classes
javac -encoding UTF-8 -d classes src\com\example\myconvenience\*.java
if errorlevel 1 exit /b 1
jar --create --file ConveniencePC.jar --main-class com.example.myconvenience.Desktop -C classes . -C resources .
