package com.ba.core.model;
import jakarta.persistence.*;

@Entity
@Table(
        name = "lesson", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"course_id", "position"})
})
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private int position;

    @Column
    private String content;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    public Lesson() {
    }

    public Lesson(String title, Integer position, String content, Course course) {
        this.title = title;
        this.position = position;
        this.content = content;
        this.course = course;
    }

    // --- Getter / Setter ---

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Integer getPosition() {
        return position;
    }

    public String getContent() {
        return content;
    }

    public Course getCourse() {
        return course;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setCourse(Course course) {
        this.course = course;
    }


}
