package cl.dssm.cgi.pac;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFCell;
import java.math.*;
public final class ExcelCells {
 private ExcelCells() {}
 public static CellType type(Cell c) { if(c==null)return CellType.BLANK;return c.getCellType()==CellType.FORMULA?c.getCachedFormulaResultType():c.getCellType();}
 public static String raw(Cell c) {
  if(c==null)return null;
  return switch(type(c)) {
   case STRING -> c.getStringCellValue();
   case NUMERIC -> c instanceof XSSFCell x ? x.getRawValue() : BigDecimal.valueOf(c.getNumericCellValue()).toPlainString();
   case BOOLEAN -> Boolean.toString(c.getBooleanCellValue());
   case ERROR -> FormulaError.forInt(c.getErrorCellValue()).getString();
   default -> null;
  };
 }
 public static String text(Cell c) { if(type(c)==CellType.ERROR)return null;String v=raw(c);if(v==null||v.isBlank())return null; if(type(c)==CellType.NUMERIC)return new BigDecimal(v).stripTrailingZeros().toPlainString();return v; }
 public static BigDecimal number(Cell c) {if(type(c)!=CellType.NUMERIC)return null;String v=raw(c);return v==null?null:new BigDecimal(v);}
 public static final String[] HEADERS = {"ESTABLECIMIENTO", "PROGRAMA", "SUBDIRECCION", "DEPARTAMENTO", "SOLICITANTE", "PRODUCTO", "CLASIFICACION", "COD ERP", "OBSERVACION", "SUBT", "ITEM", "PRECIO UNIT", "CANTIDAD TOTAL", "ENE", "FEB", "MAR", "ABR", "MAY", "JUN", "JUL", "AGO", "SEPT", "OCT", "NOV", "DIC", "TOTALES", "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre", "Total", "difer"};
 public static void validateHeader(Sheet s) { Row r=s.getRow(0); if(r==null)throw PacException.bad("Hoja sin encabezado: "+s.getSheetName());for(int i=0;i<HEADERS.length;i++)if(!HEADERS[i].equals(text(r.getCell(i))))throw PacException.bad("Encabezado no compatible: "+s.getSheetName()+" columna "+(i+1)); }
 public static boolean candidate(Row r) {return r!=null && text(r.getCell(0))!=null && text(r.getCell(5))!=null;}
}
