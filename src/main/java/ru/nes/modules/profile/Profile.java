package ru.nes.modules.profile;

import jakarta.persistence.*;
import lombok.*;
import ru.nes.modules.user.User;

@Entity
@Table(name = "profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true,
            foreignKey = @ForeignKey(name = "fk_profiles_user"))
    private User user;

    @Column(columnDefinition = "text")
    private String bio;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;
}