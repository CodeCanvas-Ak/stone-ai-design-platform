# 完整流程 - 每一步传递的数据展示

## 📍 完整流程（以"文本变大"为例，designId=123）

---

## 🔄 步骤 1: 前端调用

**文件:** `frontend/src/api/mcp.ts`  
**方法:** `sendChat("文本变大", 123)`

**传递数据:**
```typescript
{
  method: 'model/chat',
  params: {
    message: "文本变大",
    designId: 123
  }
}
```

---

## 🔄 步骤 2: 前端 → Controller (HTTP POST)

**接口:** `POST /tombstone/api/mcp/request`  
**文件:** `McpController.handleRequest()`

**HTTP 请求体 (JSON):**
```json
{
  "version": "2024-11-05",
  "method": "model/chat",
  "params": {
    "message": "文本变大",
    "designId": 123
  },
  "id": "1234567890",
  "type": "chat"
}
```

**转换为 Java 对象 (McpRequest):**
```java
McpRequest {
  version = "2024-11-05"
  method = "model/chat"
  params = {
    "message" = "文本变大",      // String
    "designId" = 123             // Integer/Long
  }
  id = "1234567890"
  type = "chat"
}
```

---

## 🔄 步骤 3: Controller → McpService

**文件:** `McpServiceImpl.handleRequest(McpRequest request)`

**接收数据:** `McpRequest`（同上）

**提取数据:**
```java
String method = request.getMethod();           // "model/chat"
Object params = request.getParams();           // Map{"message": "文本变大", "designId": 123}
```

**判断:** `method.equals("model/chat")` → 进入 `case "model/chat"`

---

## 🔄 步骤 4: McpService → LlmService

**文件:** `McpServiceImpl.handleRequest()` → `LlmServiceImpl.chatWithTools()`

**构建 LlmChatRequest:**
```java
Map<String, Object> paramsMap = (Map<String, Object>) params;
String message = (String) paramsMap.get("message");        // "文本变大"
Object designId = paramsMap.get("designId");               // 123

LlmChatRequest llmRequest = new LlmChatRequest();
llmRequest.setMessage(message);                            // "文本变大"
llmRequest.setDesignId(designId);                          // 123
llmRequest.setRequestId(request.getId());                  // "1234567890"
```

**传递数据 (LlmChatRequest):**
```java
LlmChatRequest {
  message = "文本变大"          // String
  designId = 123               // Object (Long)
  requestId = "1234567890"     // String
}
```

---

## 🔄 步骤 5: LlmService → 大模型 API (HTTP POST)

**文件:** `LlmServiceImpl.callChatCompletions(message, designId)`  
**URL:** `{baseUrl}/v1/chat/completions`  
**HTTP 方法:** `POST`

**构建请求数据:**
```java
// ✅ 修改后：只发送纯自然语言，不包含 designId
String userContent = message;  // "文本变大"（直接使用，不添加 designId）
```

**HTTP 请求体 (JSON):**
```json
{
  "model": "glm-4-9b-chat-hf",
  "messages": [
    {
      "role": "user",
      "content": "文本变大"
    }
  ]
}
```

**Java 对象 (Map<String, Object>):**
```java
Map<String, Object> payload = {
  "model" = "glm-4-9b-chat-hf",
  "messages" = [
    {
      "role" = "user",
      "content" = "文本变大"    // ✅ 纯自然语言，无 designId
    }
  ]
}
```

---

## 🔄 步骤 6: 大模型 API → LlmService (HTTP Response)

**HTTP 响应 (JSON):**
```json
{
  "conversations": [
    {
      "from": "human",
      "value": "文本变大"
    },
    {
      "from": "gpt",
      "value": "{\"tool_calls\":\"increase_font_size\",\"increment\": 10}"
    }
  ]
}
```

**转换为 Java 对象 (Map<String, Object>):**
```java
Map<String, Object> llmResponse = {
  "conversations" = [
    {
      "from" = "human",
      "value" = "文本变大"
    },
    {
      "from" = "gpt",
      "value" = "{\"tool_calls\":\"increase_font_size\",\"increment\": 10}"  // JSON 字符串
    }
  ]
}
```

---

## 🔄 步骤 7: LlmService 解析大模型响应

**文件:** `LlmServiceImpl.extractToolCallFromConversations(llmResponse)`

**解析过程:**
```java
// 1. 获取 conversations 数组
List<Map<String, Object>> conversations = llmResponse.get("conversations");

// 2. 找到最后一个 "from" = "gpt" 的对话（从后往前遍历）
Map<String, Object> gptConv = conversations.get(1);  // 最后一个元素
String from = (String) gptConv.get("from");          // "gpt"
String value = (String) gptConv.get("value");        
// value = "{\"tool_calls\":\"increase_font_size\",\"increment\": 10}"

// 3. 解析 JSON 字符串
Map<String, Object> toolCallInfo = objectMapper.readValue(value, Map.class);
```

**解析结果 (Map<String, Object>):**
```java
Map<String, Object> parsedResponse = {
  "tool_calls" = "increase_font_size",    // String (工具名称)
  "increment" = 10                        // Number (工具参数)
}
```

---

## 🔄 步骤 8: LlmService 构建工具调用请求

**文件:** `LlmServiceImpl.chatWithTools()`

**提取和构建数据:**
```java
// 1. 提取工具名称
String toolName = (String) parsedResponse.get("tool_calls");  
// toolName = "increase_font_size"

// 2. 提取参数（移除 tool_calls 字段）
Map<String, Object> arguments = new HashMap<>(parsedResponse);
arguments.remove("tool_calls");  
// 此时 arguments = {"increment": 10}

// 3. ✅ 添加 designId（从请求中获取，不来自大模型）
if (designId != null) {  // designId = 123
  arguments.put("designId", designId);  
  // arguments = {"designId": 123, "increment": 10}
}

// 4. 构建 ToolCallRequest
ToolCallRequest toolRequest = new ToolCallRequest();
toolRequest.setName(toolName);                      // "increase_font_size"
toolRequest.setArguments(arguments);                // {"designId": 123, "increment": 10}
toolRequest.setId(request.getRequestId());          // "1234567890"
```

**传递数据 (ToolCallRequest):**
```java
ToolCallRequest {
  name = "increase_font_size"           // String
  arguments = {                         // Map<String, Object>
    "designId" = 123,                   // Long (✅ 从请求中添加)
    "increment" = 10                    // Double (从大模型解析)
  }
  id = "1234567890"                     // String
}
```

---

## 🔄 步骤 9: LlmService → McpService.callTool()

**文件:** `McpServiceImpl.callTool(ToolCallRequest request)`

**接收数据:** `ToolCallRequest`（同上）

**提取数据:**
```java
String toolName = request.getName();                    // "increase_font_size"
Map<String, Object> arguments = request.getArguments(); 
// arguments = {"designId": 123, "increment": 10}

// 获取工具实例
McpTool tool = getToolMap().get(toolName);             
// tool = IncreaseFontSizeTool 实例
```

---

## 🔄 步骤 10: McpService → Tool.execute()

**文件:** `IncreaseFontSizeTool.execute(Map<String, Object> arguments)`

**接收参数 (Map<String, Object>):**
```java
Map<String, Object> arguments = {
  "designId" = 123,      // Long
  "increment" = 10       // Double
}
```

**提取参数:**
```java
Long designId = Long.valueOf(arguments.get("designId").toString());    
// designId = 123

Double increment = Double.valueOf(arguments.get("increment").toString()); 
// increment = 10.0

String textId = arguments.containsKey("textId") 
    ? arguments.get("textId").toString() 
    : null;  
// textId = null (未提供)
```

---

## 🔄 步骤 11: Tool.execute() 执行并返回

**文件:** `IncreaseFontSizeTool.execute()`

**执行逻辑:**
```java
// 构建指令对象
Map<String, Object> instruction = new HashMap<>();
instruction.put("type", "instruction");
instruction.put("action", "increase_font_size");
instruction.put("designId", designId);        // 123
instruction.put("message", "调整字体大小，增量: 10.0");

Map<String, Object> operation = new HashMap<>();
operation.put("operation", "updateTextFontSize");
operation.put("textId", textId);              // null
operation.put("increment", increment);        // 10.0

instruction.put("operation", operation);
```

**返回数据 (Map<String, Object>):**
```java
Map<String, Object> result = {
  "success" = true,                           // Boolean
  "instruction" = {                           // Map<String, Object>
    "type" = "instruction",                   // String
    "action" = "increase_font_size",          // String
    "designId" = 123,                         // Long
    "message" = "调整字体大小，增量: 10.0",  // String
    "operation" = {                           // Map<String, Object>
      "operation" = "updateTextFontSize",     // String
      "textId" = null,                        // String | null
      "increment" = 10.0                      // Double
    }
  },
  "message" = "指令已生成，等待前端执行"     // String
}
```

---

## 🔄 步骤 12: Tool → McpService.callTool()

**文件:** `McpServiceImpl.callTool()`

**构建 ToolCallResponse:**
```java
ToolCallResponse response = new ToolCallResponse();
response.setName("increase_font_size");
response.setContent(result);                  // Map<String, Object> (上一步的结果)
response.setIsError(false);
response.setErrorMessage(null);
response.setMetadata(null);
```

**返回数据 (ToolCallResponse):**
```java
ToolCallResponse {
  name = "increase_font_size"                 // String
  content = {                                 // Map<String, Object>
    "success" = true,
    "instruction" = {
      "type" = "instruction",
      "action" = "increase_font_size",
      "designId" = 123,
      "message" = "调整字体大小，增量: 10.0",
      "operation" = {
        "operation" = "updateTextFontSize",
        "textId" = null,
        "increment" = 10.0
      }
    },
    "message" = "指令已生成，等待前端执行"
  }
  isError = false                            // Boolean
  errorMessage = null                        // String | null
  metadata = null                            // Map | null
}
```

---

## 🔄 步骤 13: McpService.callTool() → LlmService

**文件:** `LlmServiceImpl.chatWithTools()`

**接收数据:** `ToolCallResponse`（同上）

**构建 McpResponse:**
```java
McpResponse response = new McpResponse();
response.setVersion("2024-11-05");
response.setId("1234567890");
response.setResult(toolResponse);            // ToolCallResponse
response.setError(null);
response.setType(null);
```

**返回数据 (McpResponse):**
```java
McpResponse {
  version = "2024-11-05"                     // String
  id = "1234567890"                          // String
  result = ToolCallResponse {                // ToolCallResponse
    name = "increase_font_size",
    content = {
      "success" = true,
      "instruction" = {...},
      "message" = "指令已生成，等待前端执行"
    },
    isError = false,
    errorMessage = null,
    metadata = null
  }
  error = null                               // McpError | null
  type = null                                // String | null
}
```

---

## 🔄 步骤 14: LlmService → McpService.handleRequest()

**文件:** `McpServiceImpl.handleRequest()`

**接收数据:** `McpResponse`（同上）

**合并响应:**
```java
response.setVersion(llmResponse.getVersion());        // "2024-11-05"
response.setId(llmResponse.getId());                  // "1234567890"
response.setResult(llmResponse.getResult());          // ToolCallResponse
response.setError(llmResponse.getError());            // null
response.setType(llmResponse.getType());              // null
```

**返回数据:** `McpResponse`（同上）

---

## 🔄 步骤 15: McpService → Controller

**文件:** `McpController.handleRequest()`

**接收数据:** `McpResponse`（同上）

**包装为 ApiResponse:**
```java
return ApiResponse.success(response);  // 包装为 ApiResponse<McpResponse>
```

---

## 🔄 步骤 16: Controller → 前端 (HTTP Response)

**HTTP 响应 (JSON):**
```json
{
  "code": 0,
  "message": "success",
  "data": {
    "version": "2024-11-05",
    "id": "1234567890",
    "result": {
      "name": "increase_font_size",
      "content": {
        "success": true,
        "instruction": {
          "type": "instruction",
          "action": "increase_font_size",
          "designId": 123,
          "message": "调整字体大小，增量: 10.0",
          "operation": {
            "operation": "updateTextFontSize",
            "textId": null,
            "increment": 10.0
          }
        },
        "message": "指令已生成，等待前端执行"
      },
      "isError": false,
      "errorMessage": null,
      "metadata": null
    },
    "error": null,
    "type": null
  }
}
```

---

## 📊 完整数据流转图

```
前端
  ↓ JSON: {"method": "model/chat", "params": {"message": "文本变大", "designId": 123}}
Controller (McpRequest)
  ↓ McpRequest {method: "model/chat", params: {message: "文本变大", designId: 123}}
McpService
  ↓ LlmChatRequest {message: "文本变大", designId: 123, requestId: "1234567890"}
LlmService
  ↓ HTTP POST: {"messages": [{"role": "user", "content": "文本变大"}]}  ✅ 无 designId
大模型 API
  ↓ HTTP Response: {"conversations": [{"from": "gpt", "value": "{\"tool_calls\":\"increase_font_size\",\"increment\": 10}"}]}
LlmService (解析)
  ↓ Map {tool_calls: "increase_font_size", increment: 10}
LlmService (构建工具请求)
  ↓ ToolCallRequest {name: "increase_font_size", arguments: {designId: 123, increment: 10}}  ✅ designId 在此添加
McpService.callTool()
  ↓ Map {designId: 123, increment: 10}
Tool.execute()
  ↓ Map {success: true, instruction: {...}}
McpService.callTool()
  ↓ ToolCallResponse {name: "increase_font_size", content: {...}, isError: false}
LlmService
  ↓ McpResponse {version: "2024-11-05", id: "1234567890", result: ToolCallResponse}
McpService
  ↓ McpResponse (同上)
Controller
  ↓ ApiResponse<McpResponse> {code: 0, message: "success", data: McpResponse}
前端
```

---

## 🔑 关键点说明

### ✅ designId 处理流程

1. **前端请求包含:** `designId: 123`
2. **发送给大模型:** ❌ **不包含** designId，只有纯自然语言 `"文本变大"`
3. **大模型返回:** 只有工具参数，如 `{"tool_calls": "increase_font_size", "increment": 10}`
4. **后续添加:** ✅ 在第 8 步中，从请求中提取 `designId` 并添加到工具参数中

### 📝 其他工具示例

#### 图片移动 ("向上挪一点", designId=123)
```
发送给大模型: "向上挪一点"
大模型返回: {"tool_calls":"move_image","deltaX": 0,"deltaY": 3}
最终工具参数: {designId: 123, deltaX: 0, deltaY: 3}  ✅ designId 在此添加
```

#### 图片放大 ("图片变大", designId=123)
```
发送给大模型: "图片变大"
大模型返回: {"tool_calls":"zoom_image","scaleFactor": 1.5}
最终工具参数: {designId: 123, scaleFactor: 1.5}  ✅ designId 在此添加
```

---

**文档版本:** 2.0 (更新：designId 不再传递给大模型)

