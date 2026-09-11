package io.github.luizfernandofonseca.igadvocacia.entities;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;



@Data
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "users")
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Users implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idUser")
    private Long idUser;

    @Column(name = "nameUser", nullable = false, length = 25)
    private String nameUser;

    @Column(name = "sobrenomeUser", nullable = false, length = 100)
    private String sobrenomeUser;

    @Column(name = "emailUser", nullable = false, unique = true, length = 100)
    private String emailUser;

    @Column(name = "passwordUser", nullable = false)
    private String passwordUser;

    @Column(name = "avatarUser")
    private String avatarUser;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    @Builder.Default
    private Role role = Role.ROLE_ADV;

    @CreatedDate
    @Column(name = "dataCriacao")
    private LocalDateTime dataCriacao;

    @LastModifiedDate
    @Column(name = "dataModificacao")
    private LocalDateTime dataModificacao;

    @CreatedBy
    @Column(name = "criadoPor")
    private String criadoPor;

    @LastModifiedBy
    @Column(name = "alteradoPor")
    private String alteradoPor;

    public Users orElseThrow(Object o) {
        return null;
    }

    public enum Role{
        ROLE_ADMIN, ROLE_ADV, ROLE_SEC
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Users user)) return false;
        return Objects.equals(getIdUser(), user.getIdUser());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdUser());
    }

    @Override
    public String toString() {
        return "User{" +
                "idUser=" + idUser +
                '}';
    }
}
