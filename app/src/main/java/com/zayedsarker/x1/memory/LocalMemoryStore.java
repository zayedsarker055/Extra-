package com.zayedsarker.x1.memory;

import android.content.SharedPreferences;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class LocalMemoryStore {
    private static final String KEY_ENTRIES = "user_memory_entries";
    private static final String SEPARATOR = ":";

    private final SharedPreferences preferences;

    public LocalMemoryStore(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    public synchronized List<MemoryEntry> getAll() {
        Set<String> stored = preferences.getStringSet(KEY_ENTRIES, Collections.emptySet());
        List<MemoryEntry> entries = new ArrayList<>();
        for (String value : new HashSet<>(stored)) {
            entries.add(decode(value));
        }
        Collections.sort(entries, (left, right) ->
                Long.compare(right.getUpdatedAt(), left.getUpdatedAt()));
        return entries;
    }

    public synchronized MemoryEntry add(String text) {
        String cleanText = requireText(text);
        MemoryEntry entry = new MemoryEntry(UUID.randomUUID().toString(),
                cleanText, System.currentTimeMillis());
        List<MemoryEntry> entries = getAll();
        entries.add(entry);
        save(entries);
        return entry;
    }

    public synchronized void update(String id, String text) {
        String cleanText = requireText(text);
        List<MemoryEntry> entries = getAll();
        boolean updated = false;
        for (int index = 0; index < entries.size(); index++) {
            MemoryEntry entry = entries.get(index);
            if (entry.getId().equals(id)) {
                entries.set(index, new MemoryEntry(id, cleanText,
                        System.currentTimeMillis()));
                updated = true;
                break;
            }
        }
        if (!updated) {
            throw new IllegalArgumentException("That memory no longer exists.");
        }
        save(entries);
    }

    public synchronized void delete(String id) {
        List<MemoryEntry> entries = getAll();
        boolean removed = false;
        for (int index = 0; index < entries.size(); index++) {
            if (entries.get(index).getId().equals(id)) {
                entries.remove(index);
                removed = true;
                break;
            }
        }
        if (!removed) {
            throw new IllegalArgumentException("That memory no longer exists.");
        }
        save(entries);
    }

    public synchronized void clear() {
        if (!preferences.edit().remove(KEY_ENTRIES).commit()) {
            throw new IllegalStateException("Could not clear saved memory.");
        }
    }

    private void save(List<MemoryEntry> entries) {
        Set<String> values = new HashSet<>();
        for (MemoryEntry entry : entries) {
            values.add(encode(entry));
        }
        if (!preferences.edit().putStringSet(KEY_ENTRIES, values).commit()) {
            throw new IllegalStateException("Could not save local memory.");
        }
    }

    private static String encode(MemoryEntry entry) {
        String encodedText = Base64.encodeToString(
                entry.getText().getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
        return entry.getId() + SEPARATOR + entry.getUpdatedAt() + SEPARATOR + encodedText;
    }

    private static MemoryEntry decode(String value) {
        String[] parts = value.split(SEPARATOR, 3);
        if (parts.length != 3) {
            throw new IllegalStateException("Saved memory is damaged and cannot be read.");
        }
        try {
            String text = new String(Base64.decode(parts[2], Base64.NO_WRAP),
                    StandardCharsets.UTF_8);
            return new MemoryEntry(parts[0], text, Long.parseLong(parts[1]));
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Saved memory is damaged and cannot be read.",
                    exception);
        }
    }

    private static String requireText(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Memory cannot be empty.");
        }
        return text.trim();
    }
}
