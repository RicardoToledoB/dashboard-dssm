package cl.dssm.cgi.pac.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="pac_auditoria")
public class PacAuditoria {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="`id`", nullable=false, columnDefinition="BIGINT")
    public Long id;
    @Column(name="`import_id`", nullable=false, columnDefinition="BIGINT")
    public Long importId;
    @Column(name="`actor`", nullable=false, columnDefinition="VARCHAR(255)")
    public String actor;
    @Column(name="`action`", nullable=false, columnDefinition="VARCHAR(50)")
    public String action;
    @Column(name="`occurred_at`", nullable=false, columnDefinition="TIMESTAMP")
    public LocalDateTime occurredAt;
    @Column(name="`detail`", nullable=true, columnDefinition="TEXT")
    public String detail;
}
