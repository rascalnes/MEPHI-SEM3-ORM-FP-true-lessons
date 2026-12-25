package ru.nes.modules.quizsubmission;

import jakarta.persistence.*;
import lombok.*;
import ru.nes.modules.quiz.Quiz;
import ru.nes.modules.user.User;

import java.time.OffsetDateTime;

@Entity
@Table(name = "quiz_submissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer score;

    @Column(name = "taken_at", nullable = false, updatable = false)
    private OffsetDateTime takenAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_quiz_submissions_quiz"))
    private Quiz quiz;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_quiz_submissions_student"))
    private User student;

    @PrePersist
    void prePersist() {
        if (takenAt == null) {
            takenAt = OffsetDateTime.now();
        }
    }
}