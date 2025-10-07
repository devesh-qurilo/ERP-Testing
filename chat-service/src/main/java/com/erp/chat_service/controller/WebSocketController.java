package com.erp.chat_service.controller;

import com.erp.chat_service.service.WebSocketService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Slf4j
@Controller
public class WebSocketController {

    @Autowired
    private WebSocketService webSocketService;

    @MessageMapping("/chat.typing")
    @SendToUser("/queue/typing")
    public WebSocketService.TypingIndicator handleTyping(
            @Payload WebSocketService.TypingIndicator typingIndicator,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        log.debug("User {} typing: {}", currentUserId, typingIndicator.isTyping());

        return typingIndicator;
    }

    @MessageMapping("/chat.online")
    public void handleOnlineStatus(
            @Payload WebSocketService.OnlineStatusUpdate statusUpdate,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        log.debug("User {} online status: {}", currentUserId, statusUpdate.isOnline());

        // Broadcast online status to all users
        webSocketService.sendOnlineStatus(currentUserId, statusUpdate.isOnline());
    }

    @MessageMapping("/chat.read-receipt")
    public void handleReadReceipt(
            @Payload WebSocketService.MessageStatusUpdate statusUpdate,
            Principal principal) {

        Long currentUserId = Long.parseLong(principal.getName());
        log.debug("User {} marked message {} as {}", currentUserId, statusUpdate.getMessageId(), statusUpdate.getStatus());

        // Notify the sender about read receipt
        webSocketService.sendMessageStatusUpdate(
                statusUpdate.getMessageId(),
                getSenderIdFromMessage(statusUpdate.getMessageId()), // You'll need to implement this
                statusUpdate.getStatus()
        );
    }

    // Helper method - you'll need to implement this based on your data access
    private Long getSenderIdFromMessage(Long messageId) {
        // This should query the database to get the sender ID of the message
        // For now, return a dummy value
        return 1L;
    }
}