package cl.dssm.cgi.pac.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="pac_subtitulos")
public class PacSubtitulos {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="`id`", nullable=false, columnDefinition="BIGINT")
    public Long id;
    @Column(name="`code`", nullable=false, columnDefinition="VARCHAR(30)")
    public String code;
}
