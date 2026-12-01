package cl.dssm.cgi.pac.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="pac_items")
public class PacItems {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="`id`", nullable=false, columnDefinition="BIGINT")
    public Long id;
    @Column(name="`subtitle_id`", nullable=true, columnDefinition="BIGINT")
    public Long subtitleId;
    @Column(name="`code`", nullable=true, columnDefinition="VARCHAR(50)")
    public String code;
    @Column(name="`label`", nullable=false, columnDefinition="TEXT")
    public String label;
}
