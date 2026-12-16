@echo off
cd /d "E:\Projects\Java\Projects\Udemy course2\eazybytes-springboot\section9\v2-springboot-cloud-config\configserver"
call mvn compile jib:dockerBuild > "E:\Projects\Java\Projects\Udemy course2\eazybytes-springboot\section9\v2-springboot-cloud-config\build-scripts\.build-logs\configserver.log" 2>&1
echo %errorlevel% > "E:\Projects\Java\Projects\Udemy course2\eazybytes-springboot\section9\v2-springboot-cloud-config\build-scripts\.build-logs\configserver.done"
