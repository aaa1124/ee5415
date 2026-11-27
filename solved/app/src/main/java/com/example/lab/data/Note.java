package com.example.lab.data;

/** One row of the notes table. */
public class Note {
    public final long id;
    public final String body;

    public Note(long id, String body) {
        this.id = id;
        this.body = body;
    }
}
