package com.dits.novaassure.utilities;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

/** Small dependency-free XLSX fixtures and server error-workbook evidence; never executes formulas. */
public final class RepublicWorkbook {
    private RepublicWorkbook() {}
    private static String escape(String s) { return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&apos;"); }
    private static String column(int value) { StringBuilder b=new StringBuilder(); for(int n=value;n>0;n=(n-1)/26)b.insert(0,(char)('A'+(n-1)%26)); return b.toString(); }
    private static void entry(ZipOutputStream zip,String name,String value)throws IOException { zip.putNextEntry(new ZipEntry(name)); zip.write(value.getBytes(StandardCharsets.UTF_8)); zip.closeEntry(); }
    public static void write(Path file,List<List<String>> rows)throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        try(ZipOutputStream z=new ZipOutputStream(Files.newOutputStream(file))) {
            entry(z,"[Content_Types].xml","<?xml version='1.0' encoding='UTF-8'?><Types xmlns='http://schemas.openxmlformats.org/package/2006/content-types'><Default Extension='rels' ContentType='application/vnd.openxmlformats-package.relationships+xml'/><Default Extension='xml' ContentType='application/xml'/><Override PartName='/xl/workbook.xml' ContentType='application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml'/><Override PartName='/xl/worksheets/sheet1.xml' ContentType='application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml'/></Types>");
            entry(z,"_rels/.rels","<?xml version='1.0' encoding='UTF-8'?><Relationships xmlns='http://schemas.openxmlformats.org/package/2006/relationships'><Relationship Id='rId1' Type='http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument' Target='xl/workbook.xml'/></Relationships>");
            entry(z,"xl/workbook.xml","<?xml version='1.0' encoding='UTF-8'?><workbook xmlns='http://schemas.openxmlformats.org/spreadsheetml/2006/main' xmlns:r='http://schemas.openxmlformats.org/officeDocument/2006/relationships'><sheets><sheet name='Fixtures' sheetId='1' r:id='rId1'/></sheets></workbook>");
            entry(z,"xl/_rels/workbook.xml.rels","<?xml version='1.0' encoding='UTF-8'?><Relationships xmlns='http://schemas.openxmlformats.org/package/2006/relationships'><Relationship Id='rId1' Type='http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet' Target='worksheets/sheet1.xml'/></Relationships>");
            StringBuilder xml=new StringBuilder("<?xml version='1.0' encoding='UTF-8'?><worksheet xmlns='http://schemas.openxmlformats.org/spreadsheetml/2006/main'><sheetData>");
            for(int i=0;i<rows.size();i++) { xml.append("<row r='").append(i+1).append("'>"); for(int j=0;j<rows.get(i).size();j++) xml.append("<c r='").append(column(j+1)).append(i+1).append("' t='inlineStr'><is><t xml:space='preserve'>").append(escape(rows.get(i).get(j))).append("</t></is></c>"); xml.append("</row>"); }
            xml.append("</sheetData></worksheet>"); entry(z,"xl/worksheets/sheet1.xml",xml.toString());
        }
    }
    private static Document xml(ZipFile zip,String name)throws Exception { var part=zip.getEntry(name); if(part==null)return null; var f=DocumentBuilderFactory.newInstance(); f.setNamespaceAware(true); f.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true); f.setFeature("http://xml.org/sax/features/external-general-entities",false); f.setFeature("http://xml.org/sax/features/external-parameter-entities",false); try(var in=zip.getInputStream(part)){return f.newDocumentBuilder().parse(in);} }
    public static List<List<String>> rows(Path file)throws Exception {
        try(ZipFile zip=new ZipFile(file.toFile())) {
            var shared=new ArrayList<String>(); var strings=xml(zip,"xl/sharedStrings.xml"); if(strings!=null) {var items=strings.getElementsByTagNameNS("*","si");for(int i=0;i<items.getLength();i++)shared.add(items.item(i).getTextContent());}
            var sheet=xml(zip,"xl/worksheets/sheet1.xml"); if(sheet==null)throw new IOException("Workbook has no first worksheet"); var result=new ArrayList<List<String>>(); var rows=sheet.getElementsByTagNameNS("*","row");
            for(int i=0;i<rows.getLength();i++) { var data=new ArrayList<String>(); var cells=((Element)rows.item(i)).getElementsByTagNameNS("*","c"); for(int j=0;j<cells.getLength();j++) {Element c=(Element)cells.item(j);int col=0;for(char ch:c.getAttribute("r").toCharArray()){if(ch<'A'||ch>'Z')break;col=col*26+ch-'A'+1;}if(col<1)throw new IOException("Missing column reference");while(data.size()<col)data.add("");var values=c.getElementsByTagNameNS("*","v");String value=values.getLength()==0?"":values.item(0).getTextContent();if("s".equals(c.getAttribute("t")))value=shared.get(Integer.parseInt(value));else if("inlineStr".equals(c.getAttribute("t"))){var is=c.getElementsByTagNameNS("*","is");value=is.getLength()==0?"":is.item(0).getTextContent();}data.set(col-1,value);}result.add(data);}
            return result;
        }
    }
}
