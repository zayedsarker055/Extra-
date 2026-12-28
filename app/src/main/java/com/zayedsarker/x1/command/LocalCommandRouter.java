package com.zayedsarker.x1.command;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LocalCommandRouter {
    private static final Pattern CALCULATION = Pattern.compile(
            "^(?:calculate|compute|what is)\\s+(.+)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern OPEN_APP = Pattern.compile(
            "^open\\s+(?:(?:the\\s+)?app\\s+)?(.+)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern OPEN_FILE = Pattern.compile(
            "^(?:open|find|show)\\s+(?:(?:the|a|an)\\s+)?"
                    + "(?:file|files|document|documents|pdf|image|photo|audio|video)(?:\\s+.*)?$",
            Pattern.CASE_INSENSITIVE);

    public Command route(String request) {
        String normalized = request == null ? "" : request.trim();
        if (normalized.isEmpty()) {
            return new Command(Action.CLARIFY, "");
        }

        String lower = normalized.toLowerCase(Locale.ROOT);
        if (OPEN_FILE.matcher(normalized).matches()) {
            return new Command(Action.PICK_FILE, "");
        }
        if (lower.equals("what time is it") || lower.equals("tell me the time")
                || lower.equals("current time")) {
            return new Command(Action.SHOW_TIME, "");
        }
        if (lower.equals("what is the date") || lower.equals("what date is it")
                || lower.equals("today's date") || lower.equals("current date")) {
            return new Command(Action.SHOW_DATE, "");
        }
        if (lower.equals("open settings") || lower.equals("open device settings")) {
            return new Command(Action.OPEN_SETTINGS, "");
        }

        Matcher calculation = CALCULATION.matcher(normalized);
        if (calculation.matches()) {
            return new Command(Action.CALCULATE, calculation.group(1).trim());
        }

        Matcher app = OPEN_APP.matcher(normalized);
        if (app.matches()) {
            String name = app.group(1).trim();
            if (name.isEmpty() || name.equalsIgnoreCase("it")
                    || name.equalsIgnoreCase("that")) {
                return new Command(Action.CLARIFY, "");
            }
            return new Command(Action.OPEN_APP, name);
        }
        if (lower.equals("open") || lower.equals("open it") || lower.equals("do that")) {
            return new Command(Action.CLARIFY, "");
        }
        return new Command(Action.UNSUPPORTED, normalized);
    }

    public enum Action {
        CALCULATE,
        OPEN_APP,
        OPEN_SETTINGS,
        PICK_FILE,
        SHOW_DATE,
        SHOW_TIME,
        CLARIFY,
        UNSUPPORTED
    }

    public static final class Command {
        private final Action action;
        private final String argument;

        private Command(Action action, String argument) {
            this.action = action;
            this.argument = argument;
        }

        public Action getAction() {
            return action;
        }

        public String getArgument() {
            return argument;
        }
    }
}
