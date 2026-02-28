@echo off
echo Refreshing Gradle dependencies...
call gradlew.bat clean
call gradlew.bat build --refresh-dependencies
echo Done!
pause

