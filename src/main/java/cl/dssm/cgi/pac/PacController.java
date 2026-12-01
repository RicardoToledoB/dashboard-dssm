package cl.dssm.cgi.pac;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;
import java.util.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import org.springframework.util.MultiValueMap;

@RestController @RequestMapping("/api/v1/pac") @SecurityRequirement(name="bearerAuth")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class PacController {
 private final PacImportService importer;private final PacQueryService reader;
 public PacController(PacImportService importer,PacQueryService reader){this.importer=importer;this.reader=reader;}
 @PostMapping(value="/importaciones",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAuthority('ROLE_ADMIN')")
 public PacImportService.Receipt upload(@RequestPart("file") MultipartFile file,Principal principal)throws IOException{return importer.importFile(file,principal.getName());}
 @GetMapping("/importaciones") @PreAuthorize("hasAuthority('ROLE_ADMIN')") public Object imports(){return reader.imports();}
 @GetMapping("/importaciones/{id}/original") @PreAuthorize("hasAuthority('ROLE_ADMIN')") public ResponseEntity<byte[]> original(@PathVariable long id){return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=PAC-importacion-"+id+".xlsx").contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")).body(reader.original(id));}
 @GetMapping("/planes") public Object plans(){return reader.plans();}
 @GetMapping("/planes/{id}/resumen") public Object summary(@PathVariable long id,@RequestParam MultiValueMap<String,String> filters){return reader.summary(id,filters);}
 @GetMapping("/planes/{id}/mensual") public Object months(@PathVariable long id,@RequestParam MultiValueMap<String,String> filters){return reader.monthly(id,filters);}
 @GetMapping("/planes/{id}/detalles") public Object details(@PathVariable long id,@RequestParam MultiValueMap<String,String> filters,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="25") int size){return reader.details(id,filters,page,size);}
 @GetMapping("/planes/{id}/detalles/{detailId}") public Object detail(@PathVariable long id,@PathVariable long detailId){return reader.detail(id,detailId);}
 @GetMapping("/planes/{id}/dimensiones") public Object dimensions(@PathVariable long id,@RequestParam MultiValueMap<String,String> filters){return reader.dimensions(id,filters);}
 @GetMapping("/planes/{id}/grupos") public Object groups(@PathVariable long id,@RequestParam MultiValueMap<String,String> filters,@RequestParam(defaultValue="establishment") String group){return reader.groups(id,filters,group);}
 @GetMapping("/planes/{id}/calidad") public Object quality(@PathVariable long id,@RequestParam MultiValueMap<String,String> filters,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="25") int size){return reader.quality(id,filters,page,size);}
 @GetMapping("/planes/{id}/calidad/resumen") public Object qualitySummary(@PathVariable long id,@RequestParam MultiValueMap<String,String> filters){return reader.qualitySummary(id,filters);}
 @GetMapping("/planes/{id}/calidad-hoja") public Object sheetQuality(@PathVariable long id){return reader.sheetQuality(id);}
 @GetMapping("/comparacion") public Object compare(@RequestParam List<Long> planIds,@RequestParam MultiValueMap<String,String> filters){return reader.compare(planIds,filters);}
 static String csv(Object value){if(value==null)return "\"\"";String s=value instanceof BigDecimal n?n.toPlainString():value.toString();if(!(value instanceof Number)&&(s.stripLeading().matches("(?s)^[=+@\\-].*")||s.startsWith("\t")||s.startsWith("\r")||s.startsWith("\n")))s="'"+s;return "\""+s.replace("\"","\"\"")+"\"";}
 static List<String> exportKeys(){List<String> keys=new ArrayList<>(List.of("source_row","establishment_source","program_source","subdirection_source","department_source","requester_source","product_source","classification_source","erp_code_source","observation","subtitle_source","item_source","unit_price","quantity_total_source","total_z_source","total_am_source","difference_source","monthly_amount"));for(int i=1;i<=12;i++){keys.add("quantity_"+i);keys.add("amount_"+i);}return keys;}
 @GetMapping("/planes/{id}/exportacion") public ResponseEntity<byte[]> export(@PathVariable long id,@RequestParam MultiValueMap<String,String> filters){List<Map<String,Object>> rows=reader.exportRows(id,filters);StringBuilder s=new StringBuilder("\uFEFF");if(!rows.isEmpty()){List<String> keys=exportKeys();s.append(String.join(";",keys)).append("\r\n");for(var row:rows)s.append(String.join(";",keys.stream().map(k->csv(row.get(k))).toList())).append("\r\n");}else{s.append(String.join(";",exportKeys())).append("\r\n");}return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=PAC-plan-"+id+".csv").contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).body(s.toString().getBytes(StandardCharsets.UTF_8));}
}
