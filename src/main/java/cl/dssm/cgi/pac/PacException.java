package cl.dssm.cgi.pac;
import org.springframework.http.HttpStatus;
public class PacException extends RuntimeException {
 public final HttpStatus status;
 public PacException(HttpStatus status,String message) { super(message);this.status=status; }
 public static PacException bad(String message) {return new PacException(HttpStatus.BAD_REQUEST,message);}
}
