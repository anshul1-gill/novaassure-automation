package com.dits.novaassure.utilities;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

/** Reads generated workbook evidence using standard JDK ZIP/XML APIs. */
public final class RepublicXlsx {
    private RepublicXlsx() {}
    private static Document xml(ZipFile zip,String name) throws Exception {
        var entry=zip.getEntry(name); if(entry==null) return null;
        DocumentBuilderFactory factory=DocumentBuilderFactory.newInstance(); factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities",false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities",false);
        try(InputStream in=zip.getInputStream(entry)) { return factory.newDocumentBuilder().parse(in); }
    }
    public static List<String> header(Path file) throws Exception {
        try(ZipFile zip=new ZipFile(file.toFile())) {
            List<String> shared=new ArrayList<>(); Document strings=xml(zip,"xl/sharedStrings.xml");
            if(strings!=null) { var items=strings.getElementsByTagNameNS("*","si"); for(int i=0;i<items.getLength();i++) shared.add(items.item(i).getTextContent()); }
            Document sheet=xml(zip,"xl/worksheets/sheet1.xml"); if(sheet==null) throw new IOException("Workbook has no first worksheet");
            var rows=sheet.getElementsByTagNameNS("*","row");
            for(int i=0;i<rows.getLength();i++) {
                Element row=(Element)rows.item(i); if(!"1".equals(row.getAttribute("r"))) continue;
                List<String> result=new ArrayList<>(); var cells=row.getElementsByTagNameNS("*","c");
                for(int j=0;j<cells.getLength();j++) {
                    Element cell=(Element)cells.item(j); String ref=cell.getAttribute("r"); int col=0;
                    for(char c:ref.toCharArray()) { if(c<'A'||c>'Z') break; col=col*26+c-'A'+1; }
                    if(col<1) throw new IOException("Workbook cell has no column reference"); while(result.size()<col) result.add("");
                    String value=""; var values=cell.getElementsByTagNameNS("*","v"); if(values.getLength()>0) value=values.item(0).getTextContent();
                    if("s".equals(cell.getAttribute("t"))) value=shared.get(Integer.parseInt(value));
                    else if("inlineStr".equals(cell.getAttribute("t"))) { var inline=cell.getElementsByTagNameNS("*","is"); value=inline.getLength()==0?"":inline.item(0).getTextContent(); }
                    result.set(col-1,value);
                }
                return result;
            }
            throw new IOException("Workbook has no header row");
        }
    }
}
