package hiRIo441;

import java.io.Serializable;

public class BookX implements Serializable {
    private static final long serialVersionUID = 20241124L;
    private int yearPublished;
    private String id, title, author, genre, code;

    public BookX() {

    }

    public BookX(String id, String title, String author, int yearPublished, String genre) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.yearPublished = yearPublished;
        this.genre = genre;
    }

    public String getAuthor() {
        return author;
    }

    public String getCode() {
        return code;
    }

    public String getGenre() {
        return genre;
    }

    public String getTitle() {
        return title;
    }

    public String getId() {
        return id;
    }

    public static long getSerialversionuid() {
        return serialVersionUID;
    }

    public int getYearPublished() {
        return yearPublished;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setYearPublished(int yearPublished) {
        this.yearPublished = yearPublished;
    }

    @Override
    public String toString() {
        return "BookX [author=" + author + ", code=" + code + ", genre=" + genre + ", id=" + id + ", title=" + title
                + ", yearPublished=" + yearPublished + "]";
    }

}
