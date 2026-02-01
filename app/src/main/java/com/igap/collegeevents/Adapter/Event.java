package com.igap.collegeevents.Adapter;

public class Event
{
    private String id;
    private String title;
    private String description;
    private String date;

    public String getImageUrl()
    {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl)
    {
        this.imageUrl = imageUrl;
    }

    private String imageUrl;
    public Event()
    {

    }
    public Event(String id, String title, String description, String date)
    {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
    }
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
}
