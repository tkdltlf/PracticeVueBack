package jsw.api.ai.controller;

import jakarta.servlet.http.HttpSession;
import jsw.api.ai.dto.Chat;
import jsw.api.ai.service.AiService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final ChatClient chatClient;

    public AiController(@Qualifier("chatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/ask")
    public String generate(@ModelAttribute Chat chat, HttpSession session) {
        String conversationId = session.getId();
        return chatClient.prompt()
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .system("""
                        Be sure to answer in Korean only.
                        Previous conversations can be used as context.
                        Use only searched documents as the basis for answers that require factual judgment or grounds.
                        If there is no relevant information in the document, state that there is no basis.
                        Answer by analyzing the data relationship because the search results may be tabular.
                        """)
                .user(chat.getMessage())
                .call()
                .content();
    }

}
