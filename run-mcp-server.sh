#!/bin/bash
# Script to run the Selenium MCP Server

# Build the project if needed
if [ ! -f "target/selenium-testing-1.0-SNAPSHOT.jar" ]; then
    echo "Building project..."
    mvn clean package -DskipTests
fi

# Run the MCP server
echo "Starting Selenium MCP Server..."
java -jar target/selenium-testing-1.0-SNAPSHOT.jar
