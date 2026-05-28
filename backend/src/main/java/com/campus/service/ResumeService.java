package com.campus.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

@Service
public class ResumeService {

    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024;

    @Autowired
    private DouBaoAIService douBaoAIService;

    public String extractText(MultipartFile file) throws Exception {
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件大小不能超过50MB");
        }

        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        String lowerName = filename.toLowerCase();

        if (lowerName.endsWith(".pdf")) {
            return extractTextFromPDF(file.getInputStream());
        } else if (lowerName.endsWith(".docx")) {
            return extractTextFromDocx(file.getInputStream());
        } else if (lowerName.endsWith(".doc")) {
            return extractTextFromDoc(file.getInputStream());
        } else if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")
                || lowerName.endsWith(".png") || lowerName.endsWith(".gif")
                || lowerName.endsWith(".webp") || lowerName.endsWith(".bmp")) {
            return extractTextFromImage(file);
        } else {
            throw new IllegalArgumentException("不支持的文件格式: " + lowerName + "，支持的格式: PDF、Word(.doc/.docx)、JPG、PNG");
        }
    }

    private String extractTextFromPDF(InputStream inputStream) throws Exception {
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);
            if (text == null || text.trim().isEmpty()) {
                throw new IllegalArgumentException("PDF文件中未检测到文字内容，请确保PDF包含可提取的文字");
            }
            return text.trim();
        }
    }

    private String extractTextFromDocx(InputStream inputStream) throws Exception {
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            XWPFWordExtractor extractor = new XWPFWordExtractor(document);
            String text = extractor.getText();
            if (text == null || text.trim().isEmpty()) {
                throw new IllegalArgumentException("Word文档中未检测到文字内容");
            }
            return text.trim();
        }
    }

    private String extractTextFromDoc(InputStream inputStream) throws Exception {
        try (HWPFDocument document = new HWPFDocument(inputStream)) {
            WordExtractor extractor = new WordExtractor(document);
            String text = extractor.getText();
            if (text == null || text.trim().isEmpty()) {
                throw new IllegalArgumentException("Word文档中未检测到文字内容");
            }
            return text.trim();
        }
    }

    private String extractTextFromImage(MultipartFile file) throws Exception {
        byte[] bytes = file.getBytes();
        String mimeType = file.getContentType();
        if (mimeType == null || !mimeType.startsWith("image/")) {
            mimeType = "image/" + getFileExtension(file.getOriginalFilename());
        }
        String base64 = Base64.getEncoder().encodeToString(bytes);
        return douBaoAIService.extractTextFromImage(base64, mimeType);
    }

    public String analyzeResume(String resumeText, String targetPosition) {
        if (targetPosition != null && !targetPosition.trim().isEmpty()) {
            String prompt = buildResumePrompt(resumeText, targetPosition.trim());
            return douBaoAIService.optimizeResume(prompt);
        }
        return douBaoAIService.optimizeResume(resumeText);
    }

    private String buildResumePrompt(String resumeText, String targetPosition) {
        return "我的目标岗位是: " + targetPosition + "\n\n以下是简历内容:\n" + resumeText;
    }

    private String getFileExtension(String filename) {
        if (filename == null) return "png";
        int dot = filename.lastIndexOf('.');
        if (dot < 0) return "png";
        String ext = filename.substring(dot + 1).toLowerCase();
        if ("jpg".equals(ext) || "jpeg".equals(ext)) return "jpeg";
        return ext;
    }
}
