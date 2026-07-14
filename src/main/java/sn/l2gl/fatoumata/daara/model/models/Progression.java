package sn.l2gl.fatoumata.daara.model.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "progressions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Progression {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "talibe_id", nullable = false)
    private Talibe talibe;

    @Column(nullable = false)
    private String sourate;

    @Column(nullable = false)
    private int nombreVersets;

    @Column(nullable = false)
    private LocalDate dateEvaluation;

    private String appreciation;
}