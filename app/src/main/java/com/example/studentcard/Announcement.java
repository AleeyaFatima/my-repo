package com.example.studentcard;

/**
 * Model class representing a campus announcement fetched from REST API and cached in SQLite.
 */
public class Announcement {
    private final int id;
    private final String title;
    private final String body;

    public Announcement(int id, String title, String body) {
        this.id = id;
        this.title = title;
        this.body = body;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }
}
