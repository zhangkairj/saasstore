package com.saasshangc.application.export;

import com.saasshangc.application.order.OrderProfitAggregation;
import com.saasshangc.domain.order.OrderSource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

@Component
public class ProfitExcelExporter {

  public byte[] export(String period, OrderProfitAggregation agg) throws IOException {
    try (XSSFWorkbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sheet = workbook.createSheet("profit");
      int rowIdx = 0;
      Row header = sheet.createRow(rowIdx++);
      header.createCell(0).setCellValue("period");
      header.createCell(1).setCellValue(period);
      rowIdx = writeSummary(sheet, rowIdx, "TOTAL", agg.salesFen(), agg.qty(), agg.profitFen());
      for (OrderSource source : OrderSource.values()) {
        var bucket = agg.bySource().get(source);
        rowIdx = writeSummary(sheet, rowIdx, source.name(),
            bucket.salesFen(), bucket.qty(), bucket.profitFen());
      }
      workbook.write(out);
      return out.toByteArray();
    }
  }

  private static int writeSummary(
      Sheet sheet, int rowIdx, String label, long salesFen, int qty, long profitFen) {
    Row row = sheet.createRow(rowIdx++);
    row.createCell(0).setCellValue(label);
    row.createCell(1).setCellValue(salesFen);
    row.createCell(2).setCellValue(qty);
    row.createCell(3).setCellValue(profitFen);
    return rowIdx;
  }
}