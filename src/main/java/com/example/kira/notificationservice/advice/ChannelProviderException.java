package com.example.kira.notificationservice.advice;

import com.example.kira.notificationservice.data.db.enums.Channel;

public class ChannelProviderException extends NotificationException {
    private final Channel channel;
    private final String recipient;
    
    public ChannelProviderException(Channel channel, String recipient, String message) {
        super(message);
        this.channel = channel;
        this.recipient = recipient;
    }
    
    public ChannelProviderException(Channel channel, String recipient, String message, Throwable cause) {
        super(message, cause);
        this.channel = channel;
        this.recipient = recipient;
    }
    
    public Channel getChannel() {
        return channel;
    }
    
    public String getRecipient() {
        return recipient;
    }
}