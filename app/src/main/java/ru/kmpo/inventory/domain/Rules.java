package ru.kmpo.inventory.domain;

import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Pattern;

/** Business rules do not depend on Android; they can be unit tested on a JVM. */
public final class Rules {
    public static final String[] STATUSES = {"STOCK", "ACTIVE", "REPAIR", "RETIRED"};
    public static final String[] CATEGORIES = {"PC", "LAPTOP", "MONITOR", "PRINTER", "NETWORK", "OTHER"};
    private Rules() {}
    public enum Error { NONE, INVENTORY, NAME, LOCATION, RESPONSIBLE, CATEGORY, STATUS, RETIRED, LENGTH }
    public static Error validate(Equipment e, String oldStatus) {
        if (e.inventory == null || !Pattern.matches("[A-Za-zА-Яа-яЁё0-9._/-]{2,30}", e.inventory)) return Error.INVENTORY;
        if (blank(e.name)) return Error.NAME;
        if (blank(e.location)) return Error.LOCATION;
        if (!Arrays.asList(CATEGORIES).contains(e.category)) return Error.CATEGORY;
        if (!Arrays.asList(STATUSES).contains(e.status)) return Error.STATUS;
        if ("ACTIVE".equals(e.status) && blank(e.responsible)) return Error.RESPONSIBLE;
        if ("RETIRED".equals(oldStatus) && !"RETIRED".equals(e.status)) return Error.RETIRED;
        if (e.name.length()>100 || e.location.length()>100 || (e.responsible!=null && e.responsible.length()>100) || (e.notes!=null && e.notes.length()>1000)) return Error.LENGTH;
        return Error.NONE;
    }
    public static boolean blank(String s) { return s==null || s.trim().isEmpty(); }
    public static boolean validLogin(String s) { return s!=null && s.matches("[a-zA-Z0-9_]{3,30}"); }
    public static boolean validPassword(String s) { return s!=null && s.length()>=6 && s.length()<=100; }
    public static boolean canEdit(String role) { return "ADMIN".equals(role)||"OPERATOR".equals(role); }
    public static boolean canDelete(String role) { return "ADMIN".equals(role); }
    public static String normalize(String s) { return s.trim().toLowerCase(Locale.ROOT); }
    public static boolean matches(Equipment e,String query) {
        String q=normalize(query);
        return normalize(e.inventory+" "+e.name+" "+e.location+" "+e.responsible).contains(q);
    }
    public static String csv(String s) {
        if (s==null) s="";
        // Prevent spreadsheet formula evaluation in exported data.
        if (!s.isEmpty() && "=+-@\t\r".indexOf(s.charAt(0))>=0) s="'"+s;
        return "\""+s.replace("\"","\"\"")+"\"";
    }
}
