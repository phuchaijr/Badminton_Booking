package com.example.badmintongo;

public class ChatMessage {
    private String message;
    private boolean isSentByMe; // true: Người dùng gửi, false: Đối phương/AI gửi
    private String time;

    public ChatMessage(String message, boolean isSentByMe, String time) {
        this.message = message;
        this.isSentByMe = isSentByMe;
        this.time = time;
    }

    public String getMessage() { return message; }
    public boolean isSentByMe() { return isSentByMe; }
    public String getTime() { return time; }
}