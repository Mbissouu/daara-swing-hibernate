package sn.l2gl.fatoumata.daara.model.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "maitres")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Maitre {

    @Id
    @Column(length = 50, unique = true, nullable = false)
    private String matricule;

    @Column(nullable = false)
    private String nom;

    @Column(nullable=false)
    private String prenom;

    private String telephone;
}