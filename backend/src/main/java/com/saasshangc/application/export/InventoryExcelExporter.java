package com.saasshangc.application.export;

import com.saasshangc.infrastructure.persistence.mybatis.catalog.InventoryRow;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

@Component
public class InventoryExcelExporter {

  public byte[] export(List<InventoryRow> rows) throws IOException {
    try (XSSFWorkbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      Sheet sheet = workbook.createSheet("inventory");
      Row header = sheet.createRow(0);
      header.createCell(0).setCellValue("productId");
      header.createCell(1).setCellValue("title");
      header.createCell(2).setCellValue("size");
      header.createCell(3).setCellValue("stockQty");
      header.createCell(4).setCellValue("status");
      int idx = 1;
      for (InventoryRow row : rows) {
        Row r = sheet.createRow(idx++);
        r.createCell(0).setCellValue(row.productId());
        r.createCell(1).setCellValue(row.productTitle());
        r.createCell(2).setCellValue(row.sizeLabel());
        r.createCell(3).setCellValue(row.stockQty());
        r.createCell(4).setCellValue(row.productStatus());
      }
      workbook.write(out);
      return out.toByteArray();
    }
  }
}