package com.aistudycompanion.models;

import com.google.gson.annotations.SerializedName;

public class AIRequest {
    @SerializedName("text")
    private String text;
    private String context;

    public AIRequest(String text) {
        this.text = text;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getContext() { return context; }
    public void setContext(String context) { this.context = context; }
}
