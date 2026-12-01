package cl.dssm.cgi.pac.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="pac_productos")
public class PacProductos {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="`id`", nullable=false, columnDefinition="BIGINT")
    public Long id;
    @Column(name="`description`", nullable=false, columnDefinition="TEXT")
    public String description;
    @Column(name="`erp_code`", nullable=true, columnDefinition="VARCHAR(80)")
    public String erpCode;
}
