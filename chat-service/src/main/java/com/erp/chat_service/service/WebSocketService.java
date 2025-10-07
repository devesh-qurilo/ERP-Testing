package com.erp.chat_service.service;

import com.erp.chat_service.dto.ChatMessageResponse;
import com.erp.chat_service.entity.ChatMessage;
import com.erp.chat_service.entity.MessageStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WebSocketService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private EmployeeService employeeService;

    public void sendMessageToUser(ChatMessage message, Long receiverId) {
        try {
            ChatMessageResponse response = convertToResponse(message, receiverId);

            // Send to specific user
            messagingTemplate.convertAndSendToUser(
                    receiverId.toString(),
                    "/queue/messages",
                    response
            );

            log.debug("Message sent via WebSocket to user: {}", receiverId);

        } catch (Exception e) {
            log.error("Error sending WebSocket message to user: {}", receiverId, e);
        }
    }

    public void sendTypingIndicator(Long senderId, Long receiverId, boolean isTyping) {
        try {
            TypingIndicator typingIndicator = new TypingIndicator(senderId, isTyping);
            messagingTemplate.convertAndSendToUser(
                    receiverId.toString(),
                    "/queue/typing",
                    typingIndicator
            );
        } catch (Exception e) {
            log.error("Error sending typing indicator", e);
        }
    }

    public void sendMessageStatusUpdate(Long messageId, Long userId, MessageStatus status) {
        try {
            MessageStatusUpdate statusUpdate = new MessageStatusUpdate(messageId, status);
            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    "/queue/message-status",
                    statusUpdate
            );
        } catch (Exception e) {
            log.error("Error sending message status update", e);
        }
    }

    public void sendOnlineStatus(Long employeeId, boolean isOnline) {
        try {
            OnlineStatusUpdate statusUpdate = new OnlineStatusUpdate(employeeId, isOnline);
            messagingTemplate.convertAndSend(
                    "/topic/online-status",
                    statusUpdate
            );
        } catch (Exception e) {
            log.error("Error sending online status update", e);
        }
    }

    private ChatMessageResponse convertToResponse(ChatMessage message, Long currentUserId) {
        ChatMessageResponse response = new ChatMessageResponse();
        response.setId(message.getId());
        response.setChatRoomId(message.getChatRoomId());
        response.setSenderId(message.getSenderId());
        response.setReceiverId(message.getReceiverId());
        response.setContent(message.getContent());
        response.setMessageType(message.getMessageType());
        response.setStatus(message.getStatus());
        response.setCreatedAt(message.getCreatedAt());
        response.setDeletedForCurrentUser(message.getDeletedForUsers().contains(currentUserId));

        return response;
    }

    // Inner classes for WebSocket messages
    public static class TypingIndicator {
        private Long senderId;
        private boolean typing;

        public TypingIndicator() {}

        public TypingIndicator(Long senderId, boolean typing) {
            this.senderId = senderId;
            this.typing = typing;
        }

        public Long getSenderId() { return senderId; }
        public void setSenderId(Long senderId) { this.senderId = senderId; }
        public boolean isTyping() { return typing; }
        public void setTyping(boolean typing) { this.typing = typing; }
    }

    public static class MessageStatusUpdate {
        private Long messageId;
        private MessageStatus status;

        public MessageStatusUpdate() {}

        public MessageStatusUpdate(Long messageId, MessageStatus status) {
            this.messageId = messageId;
            this.status = status;
        }

        public Long getMessageId() { return messageId; }
        public void setMessageId(Long messageId) { this.messageId = messageId; }
        public MessageStatus getStatus() { return status; }
        public void setStatus(MessageStatus status) { this.status = status; }
    }

    public static class OnlineStatusUpdate {
        private Long employeeId;
        private boolean online;

        public OnlineStatusUpdate() {}

        public OnlineStatusUpdate(Long employeeId, boolean online) {
            this.employeeId = employeeId;
            this.online = online;
        }

        public Long getEmployeeId() { return employeeId; }
        public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
        public boolean isOnline() { return online; }
        public void setOnline(boolean online) { this.online = online; }
    }
}