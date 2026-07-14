package sn.l2gl.fatoumata.daara.model.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "classes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Classe {

    @Id
    @Column(length = 50, unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String libelle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Niveau niveau;

    @ManyToOne
    @JoinColumn(name = "maitre_matricule", nullable = false)
    private Maitre maitre;
}