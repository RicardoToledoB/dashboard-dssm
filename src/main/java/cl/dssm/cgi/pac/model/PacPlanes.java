package cl.dssm.cgi.pac.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="pac_planes")
public class PacPlanes {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="`id`", nullable=false, columnDefinition="BIGINT")
    public Long id;
    @Column(name="`import_id`", nullable=false, columnDefinition="BIGINT")
    public Long importId;
    @Column(name="`year`", nullable=false, columnDefinition="SMALLINT")
    public Short year;
    @Column(name="`version`", nullable=false, columnDefinition="INTEGER")
    public Integer version;
    @Column(name="`status`", nullable=false, columnDefinition="VARCHAR(30)")
    public String status;
}
