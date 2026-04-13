package ru.solomaxina.bookdepository;

import java.util.UUID;
import java.util.Date;


public class Book {
    private UUID mId;
    private String mTitle;
    private Date mDate;
    private boolean mReaded;

    public Book() {
        // Генерируем уникальный идентификатор
        mId = UUID.randomUUID();
        mDate = new Date(); // текущая дата
    }
    public UUID getId() {
        return mId;
    }
    public String getTitle() {
        return mTitle;
    }
    public void setTitle(String title) {
        mTitle = title;
    }
    public Date getDate() {
        return mDate;
    }

    public void setDate(Date date) {
        mDate = date;
    }

    public boolean isReaded() {
        return mReaded;
    }

    public void setReaded(boolean readed) {
        mReaded = readed;
    }
}


