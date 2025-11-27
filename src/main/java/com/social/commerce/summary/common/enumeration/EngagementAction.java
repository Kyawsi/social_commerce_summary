package com.social.commerce.summary.common.enumeration;

public enum EngagementAction {

    REACTION(1, "reaction"),
    COMMENT(2, "comment"),
    VIEW(3, "view"),
    SHARE(4, "share");

    private final int id;
    private final String name;

    EngagementAction(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Converts a string to EngagementAction enum.
     * Returns null if the string does not match any action.
     */
    public static EngagementAction from(String name) {
        if (name == null) return null;
        for (EngagementAction action : values()) {
            if (action.getName().equalsIgnoreCase(name)) {
                return action;
            }
        }
        return null;
    }

    /**
     * Lookup by id.
     */
    public static EngagementAction fromId(int id) {
        for (EngagementAction action : values()) {
            if (action.getId() == id) return action;
        }
        return null;
    }
}
