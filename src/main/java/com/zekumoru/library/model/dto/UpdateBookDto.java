package com.zekumoru.library.model.dto;

public class UpdateBookDto {
    private String title;
    private String author;

    public UpdateBookDto() {}

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }
}