package com.commercesystem.user.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "user_role",
        uniqueConstraints={
                @UniqueConstraint(
                        columnNames={"user_id","role_id"}
                )
        }
)
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "fk_user"))
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @JoinColumn(name = "role_id", foreignKey = @ForeignKey(name = "fk_role"))
    @ManyToOne(fetch = FetchType.LAZY)
    private Role role;
}
