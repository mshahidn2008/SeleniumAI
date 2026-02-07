package com.example.mcp;

import com.example.mcp.model.*;
import com.example.mcp.service.SeleniumService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Selenium MCP Server - Implements Model Context Protocol for Selenium WebDriver
 */
public class SeleniumMcpServer {
    private static final Logger logger = LoggerFactory.getLogger(SeleniumMcpServer.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final SeleniumService seleniumService = new SeleniumService();
    private final Map<String, ToolDefinition> tools = new HashMap<>();

    public SeleniumMcpServer() {
        initializeTools();
    }

    private void initializeTools() {
        // selenium_navigate
        tools.put("selenium_navigate", new ToolDefinition(
            "selenium_navigate",
            "Navigates the browser to a specific URL",
            Map.of(
                "type", "object",
                "properties", Map.of(
                    "url", Map.of("type", "string", "description", "The URL to navigate to")
                ),
                "required", List.of("url")
            )
        ));

        // selenium_findElement
        tools.put("selenium_findElement", new ToolDefinition(
            "selenium_findElement",
            "Finds an element on the page using a selector",
            Map.of(
                "type", "object",
                "properties", Map.of(
                    "selector", Map.of("type", "string", "description", "The selector to find the element"),
                    "strategy", Map.of("type", "string", "description", "Selector strategy: css, id, xpath, name, tag, class", "default", "css")
                ),
                "required", List.of("selector")
            )
        ));

        // selenium_click
        tools.put("selenium_click", new ToolDefinition(
            "selenium_click",
            "Clicks an element on the page",
            Map.of(
                "type", "object",
                "properties", Map.of(
                    "selector", Map.of("type", "string", "description", "The selector to find the element"),
                    "strategy", Map.of("type", "string", "description", "Selector strategy: css, id, xpath, name, tag, class", "default", "css")
                ),
                "required", List.of("selector")
            )
        ));

        // selenium_sendKeys
        tools.put("selenium_sendKeys", new ToolDefinition(
            "selenium_sendKeys",
            "Sends keystrokes to an element",
            Map.of(
                "type", "object",
                "properties", Map.of(
                    "selector", Map.of("type", "string", "description", "The selector to find the element"),
                    "text", Map.of("type", "string", "description", "The text to send"),
                    "strategy", Map.of("type", "string", "description", "Selector strategy: css, id, xpath, name, tag, class", "default", "css")
                ),
                "required", List.of("selector", "text")
            )
        ));

        // selenium_getPageInfo
        tools.put("selenium_getPageInfo", new ToolDefinition(
            "selenium_getPageInfo",
            "Gets information about the current page (title, URL, page source)",
            Map.of("type", "object", "properties", Map.of())
        ));

        // selenium_takeScreenshot
        tools.put("selenium_takeScreenshot", new ToolDefinition(
            "selenium_takeScreenshot",
            "Takes a screenshot of the current page",
            Map.of("type", "object", "properties", Map.of())
        ));

        // selenium_initialize
        tools.put("selenium_initialize", new ToolDefinition(
            "selenium_initialize",
            "Initializes a WebDriver session",
            Map.of(
                "type", "object",
                "properties", Map.of(
                    "browser", Map.of("type", "string", "description", "Browser type: chrome or firefox", "default", "chrome"),
                    "headless", Map.of("type", "boolean", "description", "Run in headless mode", "default", true)
                )
            )
        ));

        // selenium_quit
        tools.put("selenium_quit", new ToolDefinition(
            "selenium_quit",
            "Closes the WebDriver session",
            Map.of("type", "object", "properties", Map.of())
        ));
    }

    public void start() {
        logger.info("Starting Selenium MCP Server...");
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
             PrintWriter writer = new PrintWriter(System.out, true)) {

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    McpRequest request = objectMapper.readValue(line, McpRequest.class);
                    McpResponse response = handleRequest(request);
                    
                    if (response != null && request.getId() != null) {
                        String responseJson = objectMapper.writeValueAsString(response);
                        writer.println(responseJson);
                        writer.flush();
                    }
                } catch (Exception e) {
                    logger.error("Error processing request", e);
                    McpResponse errorResponse = new McpResponse(
                        null,
                        new McpError(-32603, "Internal error: " + e.getMessage())
                    );
                    try {
                        String errorJson = objectMapper.writeValueAsString(errorResponse);
                        writer.println(errorJson);
                        writer.flush();
                    } catch (Exception ex) {
                        logger.error("Failed to send error response", ex);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Fatal error in MCP server", e);
        } finally {
            seleniumService.quit();
        }
    }

    private McpResponse handleRequest(McpRequest request) {
        String method = request.getMethod();
        Map<String, Object> params = request.getParams() != null ? request.getParams() : new HashMap<>();

        try {
            switch (method) {
                case "initialize":
                    return handleInitialize(request.getId(), params);
                case "tools/list":
                    return handleListTools(request.getId());
                case "tools/call":
                    return handleCallTool(request.getId(), params);
                default:
                    return new McpResponse(
                        request.getId(),
                        new McpError(-32601, "Method not found: " + method)
                    );
            }
        } catch (Exception e) {
            logger.error("Error handling request: " + method, e);
            return new McpResponse(
                request.getId(),
                new McpError(-32603, "Internal error: " + e.getMessage())
            );
        }
    }

    private McpResponse handleInitialize(String id, Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        result.put("protocolVersion", "2024-11-05");
        result.put("capabilities", Map.of("tools", Map.of()));
        result.put("serverInfo", Map.of(
            "name", "selenium-mcp-server",
            "version", "1.0.0"
        ));
        return new McpResponse(id, result);
    }

    private McpResponse handleListTools(String id) {
        Map<String, Object> result = new HashMap<>();
        result.put("tools", tools.values().stream()
            .map(tool -> {
                Map<String, Object> toolMap = new HashMap<>();
                toolMap.put("name", tool.getName());
                toolMap.put("description", tool.getDescription());
                toolMap.put("inputSchema", tool.getInputSchema());
                return toolMap;
            })
            .collect(Collectors.toList()));
        return new McpResponse(id, result);
    }

    @SuppressWarnings("unchecked")
    private McpResponse handleCallTool(String id, Map<String, Object> params) {
        String toolName = (String) params.get("name");
        Map<String, Object> arguments = (Map<String, Object>) params.getOrDefault("arguments", new HashMap<>());

        if (!tools.containsKey(toolName)) {
            return new McpResponse(
                id,
                new McpError(-32601, "Tool not found: " + toolName)
            );
        }

        try {
            Map<String, Object> result = new HashMap<>();
            
            switch (toolName) {
                case "selenium_initialize":
                    String browser = (String) arguments.getOrDefault("browser", "chrome");
                    Boolean headless = (Boolean) arguments.getOrDefault("headless", true);
                    seleniumService.initializeDriver(browser, headless);
                    result.put("success", true);
                    result.put("message", "WebDriver initialized");
                    break;

                case "selenium_navigate":
                    String url = (String) arguments.get("url");
                    seleniumService.navigate(url);
                    result.put("success", true);
                    result.put("message", "Navigated to " + url);
                    break;

                case "selenium_findElement":
                    String selector = (String) arguments.get("selector");
                    String strategy = (String) arguments.getOrDefault("strategy", "css");
                    result = seleniumService.findElement(selector, strategy);
                    break;

                case "selenium_click":
                    selector = (String) arguments.get("selector");
                    strategy = (String) arguments.getOrDefault("strategy", "css");
                    seleniumService.clickElement(selector, strategy);
                    result.put("success", true);
                    result.put("message", "Element clicked");
                    break;

                case "selenium_sendKeys":
                    selector = (String) arguments.get("selector");
                    String text = (String) arguments.get("text");
                    strategy = (String) arguments.getOrDefault("strategy", "css");
                    seleniumService.sendKeys(selector, strategy, text);
                    result.put("success", true);
                    result.put("message", "Keys sent");
                    break;

                case "selenium_getPageInfo":
                    result = seleniumService.getPageInfo();
                    break;

                case "selenium_takeScreenshot":
                    String screenshot = seleniumService.takeScreenshot();
                    result.put("screenshot", screenshot);
                    result.put("format", "base64");
                    break;

                case "selenium_quit":
                    seleniumService.quit();
                    result.put("success", true);
                    result.put("message", "WebDriver session closed");
                    break;

                default:
                    return new McpResponse(
                        id,
                        new McpError(-32601, "Tool not implemented: " + toolName)
                    );
            }

            return new McpResponse(id, result);
        } catch (Exception e) {
            logger.error("Error executing tool: " + toolName, e);
            return new McpResponse(
                id,
                new McpError(-32603, "Tool execution error: " + e.getMessage())
            );
        }
    }

    public static void main(String[] args) {
        SeleniumMcpServer server = new SeleniumMcpServer();
        server.start();
    }
}
