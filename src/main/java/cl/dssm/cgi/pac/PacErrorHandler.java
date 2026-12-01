package cl.dssm.cgi.pac;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import java.util.Map;
@RestControllerAdvice(assignableTypes=PacController.class)
public class PacErrorHandler {
 @ExceptionHandler(PacException.class) ResponseEntity<?> known(PacException e) {return ResponseEntity.status(e.status).body(Map.of("message",e.getMessage()));}
 @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<?> conflict(DataIntegrityViolationException e) {return ResponseEntity.status(409).body(Map.of("message","Conflicto de integridad; importación revertida si corresponde"));}
 @ExceptionHandler(MaxUploadSizeExceededException.class) ResponseEntity<?> tooLarge(MaxUploadSizeExceededException e) {return ResponseEntity.status(413).body(Map.of("message","Archivo superior al límite permitido"));}
}
