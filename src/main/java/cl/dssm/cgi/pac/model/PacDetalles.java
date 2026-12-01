package cl.dssm.cgi.pac.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="pac_detalles")
public class PacDetalles {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="`id`", nullable=false, columnDefinition="BIGINT")
    public Long id;
    @Column(name="`plan_id`", nullable=false, columnDefinition="BIGINT")
    public Long planId;
    @Column(name="`source_row`", nullable=false, columnDefinition="INTEGER")
    public Integer sourceRow;
    @Column(name="`establishment_id`", nullable=true, columnDefinition="BIGINT")
    public Long establishmentId;
    @Column(name="`establishment_source`", nullable=true, columnDefinition="VARCHAR(250)")
    public String establishmentSource;
    @Column(name="`program_id`", nullable=true, columnDefinition="BIGINT")
    public Long programId;
    @Column(name="`program_source`", nullable=true, columnDefinition="VARCHAR(250)")
    public String programSource;
    @Column(name="`subdirection_source`", nullable=true, columnDefinition="VARCHAR(250)")
    public String subdirectionSource;
    @Column(name="`department_source`", nullable=true, columnDefinition="VARCHAR(250)")
    public String departmentSource;
    @Column(name="`requester_source`", nullable=true, columnDefinition="VARCHAR(250)")
    public String requesterSource;
    @Column(name="`product_id`", nullable=true, columnDefinition="BIGINT")
    public Long productId;
    @Column(name="`product_source`", nullable=true, columnDefinition="TEXT")
    public String productSource;
    @Column(name="`classification_id`", nullable=true, columnDefinition="BIGINT")
    public Long classificationId;
    @Column(name="`classification_source`", nullable=true, columnDefinition="VARCHAR(150)")
    public String classificationSource;
    @Column(name="`erp_code_source`", nullable=true, columnDefinition="VARCHAR(80)")
    public String erpCodeSource;
    @Column(name="`observation`", nullable=true, columnDefinition="TEXT")
    public String observation;
    @Column(name="`subtitle_id`", nullable=true, columnDefinition="BIGINT")
    public Long subtitleId;
    @Column(name="`subtitle_source`", nullable=true, columnDefinition="VARCHAR(30)")
    public String subtitleSource;
    @Column(name="`item_id`", nullable=true, columnDefinition="BIGINT")
    public Long itemId;
    @Column(name="`item_source`", nullable=true, columnDefinition="TEXT")
    public String itemSource;
    @Column(name="`unit_price`", nullable=true, columnDefinition="DECIMAL(20,4)")
    public BigDecimal unitPrice;
    @Column(name="`quantity_total_source`", nullable=true, columnDefinition="DECIMAL(20,6)")
    public BigDecimal quantityTotalSource;
    @Column(name="`total_z_source`", nullable=true, columnDefinition="DECIMAL(20,4)")
    public BigDecimal totalZSource;
    @Column(name="`total_am_source`", nullable=true, columnDefinition="DECIMAL(20,4)")
    public BigDecimal totalAmSource;
    @Column(name="`difference_source`", nullable=true, columnDefinition="DECIMAL(20,4)")
    public BigDecimal differenceSource;
}
