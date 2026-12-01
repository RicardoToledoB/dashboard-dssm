package cl.dssm.cgi.pac.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="pac_resumen_financiero")
public class PacResumenFinanciero {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="`id`", nullable=false, columnDefinition="BIGINT")
    public Long id;
    @Column(name="`plan_id`", nullable=false, columnDefinition="BIGINT")
    public Long planId;
    @Column(name="`source_cell`", nullable=false, columnDefinition="VARCHAR(20)")
    public String sourceCell;
    @Column(name="`label_source`", nullable=false, columnDefinition="VARCHAR(100)")
    public String labelSource;
    @Column(name="`amount_source`", nullable=true, columnDefinition="DECIMAL(20,4)")
    public BigDecimal amountSource;
}
