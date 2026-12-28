package com.zayedsarker.x1.memory;

public final class MemoryEntry {
    private final String id;
    private final String text;
    private final long updatedAt;

    public MemoryEntry(String id, String text, long updatedAt) {
        this.id = id;
        this.text = text;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }
}
