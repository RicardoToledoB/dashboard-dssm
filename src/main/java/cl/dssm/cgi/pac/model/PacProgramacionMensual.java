package cl.dssm.cgi.pac.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="pac_programacion_mensual")
public class PacProgramacionMensual {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="`id`", nullable=false, columnDefinition="BIGINT")
    public Long id;
    @Column(name="`detail_id`", nullable=false, columnDefinition="BIGINT")
    public Long detailId;
    @Column(name="`month`", nullable=false, columnDefinition="SMALLINT")
    public Short month;
    @Column(name="`quantity`", nullable=true, columnDefinition="DECIMAL(20,6)")
    public BigDecimal quantity;
    @Column(name="`amount_source`", nullable=true, columnDefinition="DECIMAL(20,4)")
    public BigDecimal amountSource;
}
