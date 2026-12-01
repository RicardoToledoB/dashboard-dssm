package cl.dssm.cgi.pac.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="pac_inconsistencias")
public class PacInconsistencias {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="`id`", nullable=false, columnDefinition="BIGINT")
    public Long id;
    @Column(name="`import_id`", nullable=false, columnDefinition="BIGINT")
    public Long importId;
    @Column(name="`detail_id`", nullable=true, columnDefinition="BIGINT")
    public Long detailId;
    @Column(name="`source_sheet`", nullable=false, columnDefinition="VARCHAR(50)")
    public String sourceSheet;
    @Column(name="`source_cell`", nullable=false, columnDefinition="VARCHAR(20)")
    public String sourceCell;
    @Column(name="`rule_code`", nullable=false, columnDefinition="VARCHAR(50)")
    public String ruleCode;
    @Column(name="`raw_value`", nullable=true, columnDefinition="TEXT")
    public String rawValue;
    @Column(name="`difference`", nullable=true, columnDefinition="DECIMAL(20,4)")
    public BigDecimal difference;
    @Column(name="`status`", nullable=false, columnDefinition="VARCHAR(30)")
    public String status;
    @Column(name="`review_note`", nullable=true, columnDefinition="TEXT")
    public String reviewNote;
}
