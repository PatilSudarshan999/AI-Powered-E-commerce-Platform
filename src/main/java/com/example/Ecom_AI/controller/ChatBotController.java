package com.example.Ecom_AI.controller;

import com.example.Ecom_AI.service.ChatBotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin
public class ChatBotController {

    @Autowired
    private ChatBotService chatBotService;

    // calling response function from service layer to answer ask ai chatbot
    @GetMapping("/ask")
    public ResponseEntity<String> askBot(@RequestParam String message){
        String response = chatBotService.getBotResponse(message);
        return  ResponseEntity.ok(response);
    }
}
