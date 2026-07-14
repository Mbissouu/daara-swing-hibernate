package sn.l2gl.fatoumata.daara.model.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
@Entity
@Table(name = "talibes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Talibe {

    @Id
    @Column(length = 200, unique = true)
    private String matricule;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private LocalDate dateNaissance;

    @Column(nullable = false)
    private String nomTuteur;


    private String telephoneTuteur;

    @ManyToOne(optional = false)
    @JoinColumn(name = "classe_code")
    private Classe classe;

}
