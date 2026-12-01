package cl.dssm.cgi.pac.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="pac_importaciones")
public class PacImportaciones {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="`id`", nullable=false, columnDefinition="BIGINT")
    public Long id;
    @Column(name="`file_name`", nullable=false, columnDefinition="VARCHAR(255)")
    public String fileName;
    @Column(name="`sha256`", nullable=false, columnDefinition="CHAR(64)")
    public String sha256;
    @Column(name="`imported_at`", nullable=false, columnDefinition="TIMESTAMP")
    public LocalDateTime importedAt;
    @Column(name="`status`", nullable=false, columnDefinition="VARCHAR(30)")
    public String status;
    @Column(name="`imported_by`", nullable=false, columnDefinition="VARCHAR(255)")
    public String importedBy;
    @Lob
    @Basic(fetch=FetchType.LAZY)
    @Column(name="`original_file`", nullable=false, columnDefinition="LONGBLOB")
    public byte[] originalFile;
}
