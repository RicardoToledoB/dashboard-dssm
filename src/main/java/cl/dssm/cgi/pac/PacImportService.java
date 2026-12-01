package cl.dssm.cgi.pac;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.math.*;
import java.security.*;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.*;
import static cl.dssm.cgi.pac.ExcelCells.*;

@Service
public class PacImportService {
 private final JdbcTemplate db;
 private final boolean importsEnabled;
 public PacImportService(JdbcTemplate db,
    @Value("${app.features.pac-imports-enabled:false}") boolean importsEnabled) {
    this.db=db;
    this.importsEnabled=importsEnabled;
 }
 record Issue(String cell,String rule,String raw,BigDecimal difference){}
 public record Annual(long planId,int year,int version,int lines,int issues){}
 public record Receipt(long importId,String sha256,String status,List<Annual> years){}
 private static final String STATUS="IMPORTADO_PENDIENTE";
 private long insert(String sql,Object... args){
  GeneratedKeyHolder key=new GeneratedKeyHolder();
  db.update(c->{PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS);for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);return p;},key);
  return Objects.requireNonNull(key.getKey()).longValue();
 }
 private static String coord(Row r,int col){return CellReference.convertNumToColString(col)+(r.getRowNum()+1);}
 private static String field(Row r,int col,int max,boolean required,List<Issue> issues){
  Cell c=r.getCell(col); String v=text(c);
  if(type(c)==CellType.ERROR){issues.add(new Issue(coord(r,col),"ERROR_EXCEL",raw(c),null));return null;}
  if(v==null){if(required)issues.add(new Issue(coord(r,col),"CAMPO_VACIO",raw(c),null));return null;}
  if(max>0 && v.length()>max){issues.add(new Issue(coord(r,col),"LONGITUD_EXCEDIDA",v,null));return null;}
  return v;
 }
 private static BigDecimal amount(Row r,int col,int scale,boolean required,List<Issue> issues){
  Cell c=r.getCell(col);BigDecimal v=number(c);
  if(v==null){if(type(c)==CellType.ERROR || type(c)!=CellType.BLANK || required)issues.add(new Issue(coord(r,col),type(c)==CellType.ERROR?"ERROR_EXCEL":"NUMERO_NO_DISPONIBLE",raw(c),null));return null;}
  BigDecimal rounded=v.setScale(scale,RoundingMode.HALF_UP);
  if(rounded.precision()>20){issues.add(new Issue(coord(r,col),"FUERA_PRECISION",v.toPlainString(),null));return null;}
  if(rounded.compareTo(v)!=0 && v.subtract(rounded).abs().compareTo(new BigDecimal("0.000000001"))>0)issues.add(new Issue(coord(r,col),"REDONDEO_ALMACENAMIENTO",v.toPlainString(),null));
  return rounded;
 }
 private static BigDecimal safeDifference(BigDecimal x){return x!=null&&x.precision()<=20?x:null;}
 private int saveIssues(long importId,Long detailId,String sheet,List<Issue> issues){
  if(!issues.isEmpty())db.batchUpdate("INSERT INTO pac_inconsistencias(import_id,detail_id,source_sheet,source_cell,rule_code,raw_value,difference,status) VALUES(?,?,?,?,?,?,?,'PENDIENTE')",issues.stream().map(i->new Object[]{importId,detailId,sheet,i.cell(),i.rule(),i.raw()!=null?i.raw():(i.difference()!=null&&safeDifference(i.difference())==null?i.difference().toPlainString():null),safeDifference(i.difference())}).toList());
  return issues.size();
 }
 @Transactional(rollbackFor=Exception.class)
 public Receipt importFile(MultipartFile file,String actor) throws IOException {
  if(!importsEnabled) throw new PacException(HttpStatus.FORBIDDEN,
      "Importación PAC no habilitada; requiere aprobación y entorno controlado");
  if(file.isEmpty() || file.getSize()>20L*1024*1024)throw PacException.bad("Archivo vacío o superior a 20 MB");
  byte[] bytes=file.getBytes();String name=Objects.requireNonNullElse(file.getOriginalFilename(),"PAC.xlsx");
  name=name.replace('\\','/');name=name.substring(name.lastIndexOf('/')+1);
  if(!name.toLowerCase(Locale.ROOT).endsWith(".xlsx") || name.length()>255)throw PacException.bad("Se requiere un archivo XLSX");
  if(actor==null||actor.isBlank()||actor.length()>255)throw PacException.bad("Identidad de auditoría no válida");
  String sha;try{sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
  if(db.queryForObject("SELECT COUNT(*) FROM pac_importaciones WHERE sha256=?",Long.class,sha)>0)throw new PacException(HttpStatus.CONFLICT,"Archivo ya incorporado; consultar historial");
  try(Workbook book=new XSSFWorkbook(new ByteArrayInputStream(bytes))){
   List<Sheet> sheets=new ArrayList<>();
   for(Sheet s:book)if(s.getSheetName().matches("20[0-9]{2}")){validateHeader(s);if(s.getLastRowNum()>100000)throw PacException.bad("Hoja excede 100000 filas");sheets.add(s);}
   if(sheets.stream().mapToLong(x->(long)x.getLastRowNum()+1).sum()>100000)throw PacException.bad("Archivo excede 100000 filas anuales acumuladas");
   if(sheets.isEmpty()||sheets.size()>30)throw PacException.bad("Se requieren hojas anuales válidas (máximo 30)");
   sheets.sort(Comparator.comparing(Sheet::getSheetName));
   long iid=insert("INSERT INTO pac_importaciones(file_name,sha256,imported_at,status,imported_by,original_file) VALUES(?,?,UTC_TIMESTAMP(),?,?,?)",name,sha,STATUS,actor,bytes);
   List<Annual> annual=new ArrayList<>();
   for(Sheet s:sheets){
    int year=Integer.parseInt(s.getSheetName());
    Integer version=db.queryForObject("SELECT COALESCE(MAX(`version`),0)+1 FROM pac_planes WHERE `year`=?",Integer.class,year);
    long pid=insert("INSERT INTO pac_planes(import_id,`year`,`version`,status) VALUES(?,?,?,?)",iid,year,version,STATUS);
    int lines=0,issues=0;
    for(Row r:s){
     if(r.getRowNum()==0)continue;
     if(!candidate(r)){
      if(type(r.getCell(0))==CellType.ERROR||type(r.getCell(5))==CellType.ERROR||(text(r.getCell(0))!=null ^ text(r.getCell(5))!=null))issues+=saveIssues(iid,null,s.getSheetName(),List.of(new Issue("A"+(r.getRowNum()+1)+":F"+(r.getRowNum()+1),"FILA_NO_CANDIDATA","A o F ausente/inválida; original conservado",null)));
      continue;
     }
     List<Issue> problems=new ArrayList<>();
     String establishment=field(r,0,250,true,problems),program=field(r,1,250,false,problems),subdirection=field(r,2,250,false,problems),department=field(r,3,250,false,problems),requester=field(r,4,250,false,problems),product=field(r,5,0,true,problems),classification=field(r,6,150,true,problems),erp=field(r,7,80,true,problems),observation=field(r,8,0,false,problems),subtitle=field(r,9,30,true,problems),item=field(r,10,0,true,problems);
     BigDecimal price=amount(r,11,4,false,problems),quantity=amount(r,12,6,false,problems),z=amount(r,25,4,false,problems),am=amount(r,38,4,true,problems),diff=amount(r,39,4,false,problems);
     List<BigDecimal> qty=new ArrayList<>(),money=new ArrayList<>();BigDecimal sum=BigDecimal.ZERO;boolean complete=true;
     for(int m=0;m<12;m++){qty.add(amount(r,13+m,6,false,problems));BigDecimal v=amount(r,26+m,4,true,problems);money.add(v);if(v==null)complete=false;else sum=sum.add(v);}
     if(complete && am!=null && sum.subtract(am).abs().compareTo(new BigDecimal("0.01"))>0)problems.add(new Issue("AA"+(r.getRowNum()+1)+":AM"+(r.getRowNum()+1),"MESES_VS_AM",null,sum.subtract(am)));
     if(complete && z!=null && sum.subtract(z).abs().compareTo(new BigDecimal("0.01"))>0)problems.add(new Issue("Z"+(r.getRowNum()+1)+":AL"+(r.getRowNum()+1),"MESES_VS_Z",null,sum.subtract(z)));
     long did=insert("INSERT INTO pac_detalles(plan_id,source_row,establishment_source,program_source,subdirection_source,department_source,requester_source,product_source,classification_source,erp_code_source,observation,subtitle_source,item_source,unit_price,quantity_total_source,total_z_source,total_am_source,difference_source) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",pid,r.getRowNum()+1,establishment,program,subdirection,department,requester,product,classification,erp,observation,subtitle,item,price,quantity,z,am,diff);
     List<Object[]> months=new ArrayList<>();for(int m=0;m<12;m++)months.add(new Object[]{did,m+1,qty.get(m),money.get(m)});
     db.batchUpdate("INSERT INTO pac_programacion_mensual(detail_id,`month`,quantity,amount_source) VALUES(?,?,?,?)",months);
     issues+=saveIssues(iid,did,s.getSheetName(),problems);lines++;
    }
    if(lines==0)throw PacException.bad("Hoja anual sin líneas: "+year);
    for(int rowIndex:new int[]{2,3,5}){
     Row r=s.getRow(rowIndex);List<Issue> p=new ArrayList<>();
     String label=r==null?null:field(r,42,100,true,p);BigDecimal v=r==null?null:amount(r,41,4,true,p);
     if(label==null)label="ETIQUETA_NO_DISPONIBLE";
     db.update("INSERT INTO pac_resumen_financiero(plan_id,source_cell,label_source,amount_source) VALUES(?,?,?,?)",pid,"AP"+(rowIndex+1),label,v);
     if(r==null)p.add(new Issue("AP"+(rowIndex+1),"RESUMEN_AUSENTE",null,null));
     issues+=saveIssues(iid,null,s.getSheetName(),p);
    }
    annual.add(new Annual(pid,year,version,lines,issues));
   }
   db.update("INSERT INTO pac_auditoria(import_id,actor,action,occurred_at,detail) VALUES(?,?,'IMPORTACION',UTC_TIMESTAMP(),?)",iid,actor,"SHA256="+sha+"; hojas="+annual.size());
   return new Receipt(iid,sha,STATUS,List.copyOf(annual));
  }catch(org.apache.poi.ooxml.POIXMLException e){throw PacException.bad("Archivo XLSX no válido");}
 }
}
