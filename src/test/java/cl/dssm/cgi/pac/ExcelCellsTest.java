package cl.dssm.cgi.pac;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class ExcelCellsTest {
 @Test void preservesCachedNumbersAndErrors() throws Exception {try(var w=new XSSFWorkbook()){var s=w.createSheet("2026");var r=s.createRow(0);var a=r.createCell(0);a.setCellValue(125.5);var f=r.createCell(1);f.setCellFormula("A1*2");w.getCreationHelper().createFormulaEvaluator().evaluateFormulaCell(f);assertEquals(0,new BigDecimal("251").compareTo(ExcelCells.number(f)));var e=r.createCell(2);e.setCellErrorValue(FormulaError.REF.getCode());assertNull(ExcelCells.number(e));assertEquals("#REF!",ExcelCells.raw(e));assertNull(ExcelCells.number(r.getCell(3)));}}
 @Test void validatesHeaderAndCandidate()throws Exception{try(var w=new XSSFWorkbook()){var s=w.createSheet("2026");var h=s.createRow(0);for(int i=0;i<ExcelCells.HEADERS.length;i++)h.createCell(i).setCellValue(ExcelCells.HEADERS[i]);ExcelCells.validateHeader(s);var r=s.createRow(1);r.createCell(0).setCellValue("SSM");assertFalse(ExcelCells.candidate(r));r.createCell(5).setCellValue("Producto");assertTrue(ExcelCells.candidate(r));h.getCell(0).setCellValue("INVALIDO");assertThrows(PacException.class,()->ExcelCells.validateHeader(s));}}
 @Test void csvNeutralizesFormula(){assertEquals("\"'=1+1\"",PacController.csv("=1+1"));assertEquals("\"-5\"",PacController.csv(new BigDecimal("-5")));}
}
