package org.example.profile.entity;

import jakarta.persistence.*;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "user_skill_in_job")
public class UserSkillInJob {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer userSkillInJobId;

    @ManyToOne
    @JoinColumn(name = "user_job_id")
    private UserJob userJob;

    @ManyToOne
    @JoinColumn(name = "skill_id")
    private Skill skill;

    @Column(nullable = false)
    private String level; // Beginner / Intermediate / Advanced
}
