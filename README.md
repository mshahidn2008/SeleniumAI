# Selenium Testing Project with MCP Server

A Maven project for Selenium WebDriver testing with an integrated Model Context Protocol (MCP) server that enables AI agents to control web browsers.

## Features

- **Selenium WebDriver Testing**: JUnit-based test framework
- **MCP Server**: Model Context Protocol server for AI agent integration
- **Browser Automation**: Support for Chrome and Firefox
- **Multiple Tools**: Navigate, find elements, click, send keys, take screenshots, and more

## Prerequisites

- Java 11 or higher
- Maven 3.6 or higher
- Chrome or Firefox browser installed
- (Optional) MCP client like Cursor or Claude Desktop

**Note:** With Selenium 4.6+, WebDriver is automatically managed. You just need the browser installed.

## Project Structure

```
.
├── pom.xml
├── README.md
├── mcp-config.json          # MCP server configuration
├── run-mcp-server.sh        # Linux/Mac script to run MCP server
├── run-mcp-server.bat       # Windows script to run MCP server
└── src
    ├── main
    │   ├── java
    │   │   └── com
    │   │       └── example
    │   │           ├── App.java
    │   │           └── mcp
    │   │               ├── SeleniumMcpServer.java    # MCP server main class
    │   │               ├── model/                    # MCP protocol models
    │   │               └── service/                  # Selenium service
    │   └── resources
    │       └── logback.xml                          # Logging configuration
    └── test
        └── java
            └── com
                └── example
                    └── SimpleSeleniumTest.java
```

## Quick Start

### 1. Build the Project

```bash
mvn clean package
```

This will create an executable JAR file at `target/selenium-testing-1.0-SNAPSHOT.jar`.

### 2. Run Tests

```bash
mvn test
```

Or run a specific test:
```bash
mvn test -Dtest=SimpleSeleniumTest
```

### 3. Run MCP Server

**Windows:**
```bash

run-mcp-server.bat
```

**Linux/Mac:**
```bash
chmod +x run-mcp-server.sh
./run-mcp-server.sh
```

**Or directly:**
```bash
java -jar target/selenium-testing-1.0-SNAPSHOT.jar
```

## MCP Server Integration

### Available Tools

The MCP server exposes the following tools:

1. **selenium_initialize** - Initialize a WebDriver session
   - Parameters: `browser` (chrome/firefox), `headless` (boolean)

2. **selenium_navigate** - Navigate to a URL
   - Parameters: `url` (string)

3. **selenium_findElement** - Find an element on the page
   - Parameters: `selector` (string), `strategy` (css/id/xpath/name/tag/class)

4. **selenium_click** - Click an element
   - Parameters: `selector` (string), `strategy` (string)

5. **selenium_sendKeys** - Send text to an element
   - Parameters: `selector` (string), `text` (string), `strategy` (string)

6. **selenium_getPageInfo** - Get page information (title, URL, source)
   - No parameters

7. **selenium_takeScreenshot** - Take a screenshot
   - No parameters
   - Returns: Base64-encoded screenshot

8. **selenium_quit** - Close the WebDriver session
   - No parameters

### Integration with Cursor

1. Build the project:
   ```bash
   mvn clean package
   ```

2. In Cursor, go to Settings > Features > MCP

3. Add a new MCP server with:
   - **Name**: `Selenium Server`
   - **Transport**: `stdio`
   - **Command**: `java`
   - **Args**: `["-jar", "/absolute/path/to/target/selenium-testing-1.0-SNAPSHOT.jar"]`
   - **Working Directory**: `/absolute/path/to/project`

4. Save and restart Cursor

### Integration with Claude Desktop

1. Build the project:
   ```bash
   mvn clean package
   ```

2. Edit Claude Desktop configuration file (location varies by OS):
   - **Windows**: `%APPDATA%\Claude\claude_desktop_config.json`
   - **Mac**: `~/Library/Application Support/Claude/claude_desktop_config.json`
   - **Linux**: `~/.config/Claude/claude_desktop_config.json`

3. Add the server configuration:
   ```json
   {
     "mcpServers": {
       "selenium-mcp-server": {
         "command": "java",
         "args": [
           "-jar",
           "/absolute/path/to/target/selenium-testing-1.0-SNAPSHOT.jar"
         ],
         "cwd": "/absolute/path/to/project"
       }
     }
   }
   ```

4. Restart Claude Desktop

## Dependencies

- **Selenium Java**: 4.15.0
- **JUnit Jupiter**: 5.10.0
- **Jackson**: 2.15.2 (JSON processing for MCP protocol)
- **SLF4J/Logback**: Logging framework

## MCP Protocol

The server implements the Model Context Protocol (MCP) specification, communicating via JSON-RPC over stdio. It supports:

- Protocol version: 2024-11-05
- Tools capability
- Standard MCP initialization and tool calling

## Development

### Building

```bash
mvn clean compile
```

### Running Tests

```bash
mvn test
```

### Creating Executable JAR

```bash
mvn clean package
```

The executable JAR includes all dependencies and can be run standalone.

### Debugging

Enable debug logging by modifying `src/main/resources/logback.xml`:

```xml
<logger name="com.example.mcp" level="DEBUG" />
```

## Example Usage

### Using MCP Tools (via AI Agent)

Once integrated with an MCP client, you can use natural language commands like:

- "Navigate to https://example.com"
- "Find the search box and type 'selenium'"
- "Click the submit button"
- "Take a screenshot of the page"

### Writing Tests

See `SimpleSeleniumTest.java` for examples of writing JUnit tests with Selenium.

## Notes

- The default browser is Chrome. Change it in the tool call or test setup
- Headless mode is enabled by default for MCP server. Disable it via the `selenium_initialize` tool
- Make sure your browser version is compatible with Selenium 4.15.0
- The MCP server runs indefinitely until stopped (Ctrl+C)

## Troubleshooting

**WebDriver not found:**
- Ensure Chrome or Firefox is installed
- Selenium 4.6+ automatically manages drivers

**MCP server not responding:**
- Check that the JAR file was built successfully
- Verify Java is in your PATH
- Check logs for errors

**Connection issues:**
- Ensure the MCP client configuration uses absolute paths
- Verify the working directory is correct
