package com.yolen.framework.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/08 10:00
 * @Describe: Excel 导出工具类（基于 EasyExcel）
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ExcelUtils {

    /**
     * 导出 Excel 并写入 HTTP 响应（供前端下载），列头由 clazz 字段上的 @ExcelProperty 注解定义
     * @param response HTTP 响应
     * @param data     数据列表（为空时会导出仅含列头的空 Excel）
     * @param clazz    数据类型
     * @param fileName 导出文件名（不含后缀）
     * @param <T>      数据类型
     */
    public static <T> void export(HttpServletResponse response, List<T> data, Class<T> clazz, String fileName) {
        setResponseHeaders(response, fileName);
        try {
            EasyExcel.write(response.getOutputStream(), clazz)
                    .excelType(ExcelTypeEnum.XLSX)
                    .sheet("Sheet1")
                    .doWrite(data);
            log.info("Excel 导出成功：{}，共 {} 条", fileName, size(data));
        } catch (IOException e) {
            log.error("Excel 导出失败：{}", fileName, e);
            throw new RuntimeException("Excel 导出失败：" + fileName, e);
        }
    }

    /**
     * 导出 Excel（自动列宽），会根据单元格内容长度自动调整列宽
     * @param response HTTP 响应
     * @param data     数据列表
     * @param clazz    数据类型
     * @param fileName 导出文件名
     * @param <T>      数据类型
     */
    public static <T> void exportWithAutoWidth(HttpServletResponse response, List<T> data, Class<T> clazz, String fileName) {
        setResponseHeaders(response, fileName);
        try {
            EasyExcel.write(response.getOutputStream(), clazz)
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                    .excelType(ExcelTypeEnum.XLSX)
                    .sheet("Sheet1")
                    .doWrite(data);
            log.info("Excel 导出成功（自动列宽）：{}，共 {} 条", fileName, size(data));
        } catch (IOException e) {
            log.error("Excel 导出失败：{}", fileName, e);
            throw new RuntimeException("Excel 导出失败：" + fileName, e);
        }
    }

    /**
     * 设置 HTTP 响应头，使浏览器以附件形式下载 Excel 文件
     * @param response HTTP响应
     * @param fileName 文件名
     */
    private static void setResponseHeaders(HttpServletResponse response, String fileName) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        response.setHeader("Content-disposition",
                "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");
    }

    /**
     * 安全获取列表大小（避免 NPE）
     * @param list 列表
     * @return 列表大小
     */
    private static int size(List<?> list) {
        return list == null ? 0 : list.size();
    }
}
