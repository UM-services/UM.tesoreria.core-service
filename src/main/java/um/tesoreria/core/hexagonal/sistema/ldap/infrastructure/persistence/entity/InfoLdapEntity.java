package um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "info_ldap")
public class InfoLdapEntity {

    @Id
    @Column(name = "persona_id")
    private BigDecimal personaId;

    @Column(name = "dominio")
    private String dominio;

    @Column(name = "email_institucional")
    private String emailInstitucional;

    @Column(name = "apellido")
    private String apellido;

    @Column(name = "nombre")
    private String nombre;

}
