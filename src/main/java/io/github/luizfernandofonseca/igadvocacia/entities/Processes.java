package io.github.luizfernandofonseca.igadvocacia.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "processes")
public class Processes implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idProcess")
    private Long idProcess;

    @Column(name = "numberProcess", nullable = false, length = 20, unique = true)
    private String numberProcess;

    @Column(name = "customer", length = 30)
    private String customer;

    @ElementCollection
    @CollectionTable(name = "process_opposingParties", joinColumns = @JoinColumn(name = "idProcess"))
    @Column(name = "opposingParty", length = 30)
    @BatchSize(size = 20)
    private List<String> opposingParty;

    @ManyToMany
    @JoinTable(
            name = "process_advocates",
            joinColumns = @JoinColumn(name = "process_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    @BatchSize(size = 20)
    private List<Users> userAdvocate;

    @Column(name = "vara", length = 30)
    private String vara;

    @Column(name = "description_process", length = 255)
    private String description_process;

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

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Processes processes)) return false;
        return Objects.equals(idProcess, processes.idProcess);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idProcess);
    }

    @Override
    public String toString() {
        return "Processes{" +
                "idProcess=" + idProcess +
                '}';
    }
}
