package application.service;

import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DetailedTextStripper extends PDFTextStripper {
    private final Map<Integer, Map<String, Object>> pages = new HashMap<>();

    public DetailedTextStripper() throws IOException {
    }

    @Override
    protected void startPage(org.apache.pdfbox.pdmodel.PDPage page) throws IOException {
        super.startPage(page);
        int pageNum = getCurrentPageNo();
        Map<String, Object> pageData = new HashMap<>();
        pageData.put("annotation", new ArrayList<>()); // Placeholder
        pageData.put("lineInfo", new ArrayList<Map<String, Object>>());
        pages.put(pageNum, pageData);
    }

    @Override
    protected void writeString(String text, List<TextPosition> textPositions) throws IOException {
        int pageNum = getCurrentPageNo();
        Map<String, Object> pageData = pages.get(pageNum);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> lineInfo = (List<Map<String, Object>>) pageData.get("lineInfo");

        Map<String, Object> line = new HashMap<>();
        line.put("text", text);
        line.put("page", pageNum);

        List<Map<String, Object>> chars = new ArrayList<>();
        for (TextPosition textPosition : textPositions) {
            Map<String, Object> charInfo = new HashMap<>();
            charInfo.put("text", textPosition.getUnicode());
            charInfo.put("x0", textPosition.getXDirAdj());
            charInfo.put("x1", textPosition.getXDirAdj() + textPosition.getWidthDirAdj());
            charInfo.put("top", textPosition.getYDirAdj()); // Approximate top
            charInfo.put("bottom", textPosition.getYDirAdj() + textPosition.getHeightDir());
            charInfo.put("width", textPosition.getWidthDirAdj());
            charInfo.put("height", textPosition.getHeightDir());
            charInfo.put("fontsize", textPosition.getFontSizeInPt());
            charInfo.put("fontname", textPosition.getFont().getName());
            charInfo.put("rotation", textPosition.getDir());
            charInfo.put("page_number", pageNum);
            
            // Additional fields to match JSON roughly
            charInfo.put("widthOfSpace", textPosition.getWidthOfSpace());
            charInfo.put("fontType", "Font"); // Placeholder
            charInfo.put("fontSubType", textPosition.getFont().getSubType());

            chars.add(charInfo);
        }
        line.put("chars", chars);
        lineInfo.add(line);
    }

    public Map<Integer, Map<String, Object>> getPages() {
        return pages;
    }
}
