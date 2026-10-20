package com.dits.novaassure.utilities;

import java.util.*;

/** Reads CSV evidence including escaped quotes, commas and line breaks inside fields. */
public final class RepublicCsv {
    private RepublicCsv() {}
    public static List<List<String>> parse(String text) {
        if(text.startsWith("\uFEFF")) text=text.substring(1);
        List<List<String>> rows=new ArrayList<>(); List<String> row=new ArrayList<>(); StringBuilder field=new StringBuilder(); boolean quoted=false;
        for(int i=0;i<text.length();i++) {
            char c=text.charAt(i);
            if(c=='"') { if(quoted&&i+1<text.length()&&text.charAt(i+1)=='"') { field.append('"'); i++; } else quoted=!quoted; }
            else if(c==','&&!quoted) { row.add(field.toString()); field.setLength(0); }
            else if((c=='\n'||c=='\r')&&!quoted) { row.add(field.toString()); field.setLength(0); rows.add(row); row=new ArrayList<>(); if(c=='\r'&&i+1<text.length()&&text.charAt(i+1)=='\n') i++; }
            else field.append(c);
        }
        if(quoted) throw new IllegalArgumentException("Unterminated quoted CSV field");
        if(field.length()>0||!row.isEmpty()) { row.add(field.toString()); rows.add(row); }
        return rows;
    }
}
