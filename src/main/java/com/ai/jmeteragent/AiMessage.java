package com.ai.jmeteragent;

import java.util.Date;

/**
 * Data model for chat messages in the AI Assistant
 */
public class AiMessage {
    public enum MessageType {
        USER,
        AI,
        SYSTEM
    }

    private final String content;
    private final MessageType type;
    private final Date timestamp;

    /**
     * Create a new message
     * 
     * @param content The message content
     * @param type The message type (USER, AI, or SYSTEM)
     */
    public AiMessage(String content, MessageType type) {
        this.content = content;
        this.type = type;
        this.timestamp = new Date();
    }

    /**
     * Get the message content
     * 
     * @return The message content
     */
    public String getContent() {
        return content;
    }

    /**
     * Get the message type
     * 
     * @return The message type
     */
    public MessageType getType() {
        return type;
    }

    /**
     * Get the message timestamp
     * 
     * @return The message timestamp
     */
    public Date getTimestamp() {
        return timestamp;
    }

    /**
     * Check if this is a user message
     * 
     * @return true if this is a user message
     */
    public boolean isUserMessage() {
        return type == MessageType.USER;
    }

    /**
     * Check if this is an AI message
     * 
     * @return true if this is an AI message
     */
    public boolean isAiMessage() {
        return type == MessageType.AI;
    }

    /**
     * Check if this is a system message
     * 
     * @return true if this is a system message
     */
    public boolean isSystemMessage() {
        return type == MessageType.SYSTEM;
    }
}