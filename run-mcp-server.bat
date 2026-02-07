@echo off
REM Script to run the Selenium MCP Server on Windows

REM Build the project if needed
if not exist "target\selenium-testing-1.0-SNAPSHOT.jar" (
    echo Building project...
    call mvn clean package -DskipTests
)

REM Run the MCP server
echo Starting Selenium MCP Server...
java -jar target\selenium-testing-1.0-SNAPSHOT.jar
