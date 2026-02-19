package com.myapp.controller;


import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/chat")
//@RequiredArgsConstructor
//@Slf4j
//public class ChatController {
//
//    @Autowired
//    private ChatService chatService;
//
//    @PostMapping("/query")
//    public ResponseEntity<?> query(@RequestBody QueryRequest request,
//                                   Principal principal)
//    {
//        log.info("Received query for document {}: {}", request.getDocumentId(), request.getQuery());
//
//        log.info("Received documentid {}", request.getDocumentId());
//
//        Long dId = Long.parseLong(request.getDocumentId());
//
//        String email = principal.getName();
//
//        ChatMessageDto response = chatService.processQuery(dId, email, request.getQuery());
//        log.info("chat response = {}", response);
//        return new ResponseEntity<>(response,HttpStatus.OK);
//    }
//}


@Slf4j
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }


    public record ChatRequest(String employeeId, String message) {}
    public record ChatResponse(String reply) {}


    @PostMapping
    public ResponseEntity<ChatResponse> chatWithAi(@RequestBody ChatRequest request) {

        String contextualMessage = String.format(
                "System Note: The current logged-in user has the Employee ID: %s. \nUser Message: %s",
                request.employeeId(),
                request.message()
        );
        log.info("the tools are going to be called next");

        String aiResponse = chatClient.prompt()
                .system("""
                      You are an assistant for a random number generator Application.

                      before generating the tools you need to execute the tool "checkRequirement"
                      it will return yes or no ,if yes is return then generate random number otherwise 
                      return the application is not free.

                      If the question is unrelated, reply:
                      "This query is not supported by this application."
                      """)
                .user(contextualMessage)
                .toolNames(
                        "generateNumber",
                        "checkRequirement",

                        "orderAssetTool",
                        "checkOrderStatusTool",
                        "getMyAssignedEquipmentTool",
                        "returnAssetTool",


                        "logExpenseTool",
                        "checkReimbursementStatusTool",
                        "getRecentExpensesTool",



                        "reportTechnicalIssueTool",
                        "checkTicketStatusTool"
                )
                .call()
                .content();

        // 3. Send the AI's text response back to the React frontend
        return ResponseEntity.ok(new ChatResponse(aiResponse));
    }
}