package com.example.santanderfoods.santanderfoods.usuario.entidades;

import com.example.santanderfoods.santanderfoods.Restaurantes.entidades.Restaurantes;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "restaurante_permisos",
        uniqueConstraints = @UniqueConstraint(columnNames = {"restaurante_id", "permiso_id"})
)
public class RestaurantePermiso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idRestaurantePermiso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurante_id", nullable = false)
    private Restaurantes restaurante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "permiso_id", nullable = false)
    private Permiso permiso;
}
