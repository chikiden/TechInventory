package ru.kmpo.inventory.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Base64;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import ru.kmpo.inventory.domain.Equipment;
import ru.kmpo.inventory.domain.Passwords;
import ru.kmpo.inventory.domain.Rules;

/** Local repository. Equipment changes and their audit records are atomic. */
public class InventoryDb extends SQLiteOpenHelper {
    public static final String DB_NAME = "inventory.db";
    public static final int MAX_PHOTO_BYTES=512*1024;
    public InventoryDb(Context context) { this(context, DB_NAME); }
    public InventoryDb(Context context, String name) { super(context.getApplicationContext(), name, null, 1); }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users(login TEXT PRIMARY KEY, salt TEXT NOT NULL, password TEXT NOT NULL, recovery_salt TEXT NOT NULL, recovery TEXT NOT NULL, role TEXT NOT NULL CHECK(role IN ('ADMIN','OPERATOR')))");
        db.execSQL("CREATE TABLE equipment(id TEXT PRIMARY KEY, inventory TEXT NOT NULL, inventory_key TEXT NOT NULL UNIQUE, name TEXT NOT NULL, category TEXT NOT NULL, location TEXT NOT NULL, responsible TEXT NOT NULL, status TEXT NOT NULL, notes TEXT NOT NULL, updated INTEGER NOT NULL, photo BLOB)");
        db.execSQL("CREATE TABLE history(id TEXT PRIMARY KEY, equipment_id TEXT NOT NULL, inventory TEXT NOT NULL, action TEXT NOT NULL, before_status TEXT NOT NULL, after_status TEXT NOT NULL, actor TEXT NOT NULL, date INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX history_equipment ON history(equipment_id,date)");
        createUser(db,"admin","admin123","DEMO-2026","ADMIN");
        seed(db,"IT-001","Системный блок Dell OptiPlex 7090","PC","Кабинет 201","Иванов И. И.","ACTIVE");
        seed(db,"IT-002","Ноутбук Lenovo ThinkPad E14","LAPTOP","Склад № 1","","STOCK");
        seed(db,"IT-003","Монитор Samsung S24R350","MONITOR","Кабинет 203","Петрова А. С.","ACTIVE");
        seed(db,"IT-004","Принтер HP LaserJet Pro M404","PRINTER","Сервисный отдел","","REPAIR");
        seed(db,"IT-005","Коммутатор D-Link DGS-1016D","NETWORK","Серверная","","STOCK");
        seed(db,"IT-006","Системный блок HP ProDesk 400","PC","Склад № 1","","RETIRED");
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldVersion,int newVersion) { throw new IllegalStateException("No migration for version "+oldVersion); }
    private void seed(SQLiteDatabase db,String inventory,String name,String category,String location,String responsible,String status) {
        Equipment e=new Equipment(UUID.randomUUID().toString(),inventory,name,category,location,responsible,status,"",System.currentTimeMillis(),null);
        db.insertOrThrow("equipment",null,values(e));
        audit(db,e,"CREATE","",status,"admin");
    }
    private void createUser(SQLiteDatabase db,String login,String password,String recovery,String role) {
        ContentValues v=new ContentValues(); String salt=Passwords.token(16), rs=Passwords.token(16);
        v.put("login",Rules.normalize(login)); v.put("salt",salt); v.put("password",Passwords.hash(password,salt));
        v.put("recovery_salt",rs); v.put("recovery",Passwords.hash(recovery,rs)); v.put("role",role);
        db.insertOrThrow("users",null,v);
    }
    public String register(String login,String password) {
        if (!Rules.validLogin(login)||!Rules.validPassword(password)) throw new IllegalArgumentException("credentials");
        String code=Passwords.token(8).toUpperCase(java.util.Locale.ROOT);
        createUser(getWritableDatabase(),login,password,code,"OPERATOR"); return code;
    }
    public String authenticate(String login,String password) {
        if (!Rules.validLogin(login)||password==null||password.length()>100) return null;
        try(Cursor c=getReadableDatabase().query("users",null,"login=?",new String[]{Rules.normalize(login)},null,null,null)) {
            if (!c.moveToFirst()||!Passwords.verify(password,str(c,"salt"),str(c,"password"))) return null;
            return str(c,"role");
        }
    }
    public String role(String login) {
        if (login==null) return null;
        try(Cursor c=getReadableDatabase().query("users",new String[]{"role"},"login=?",new String[]{login},null,null,null)) { return c.moveToFirst()?c.getString(0):null; }
    }
    public String recover(String login,String code,String password) {
        if (!Rules.validLogin(login)||!Rules.validPassword(password)||code==null||code.length()>100) return null;
        SQLiteDatabase db=getWritableDatabase();
        try(Cursor c=db.query("users",null,"login=?",new String[]{Rules.normalize(login)},null,null,null)) {
            if (!c.moveToFirst()||!Passwords.verify(code.trim().toUpperCase(java.util.Locale.ROOT),str(c,"recovery_salt"),str(c,"recovery"))) return null;
        }
        String newCode=Passwords.token(8).toUpperCase(java.util.Locale.ROOT), salt=Passwords.token(16), rs=Passwords.token(16);
        ContentValues v=new ContentValues(); v.put("salt",salt); v.put("password",Passwords.hash(password,salt)); v.put("recovery_salt",rs); v.put("recovery",Passwords.hash(newCode,rs));
        db.update("users",v,"login=?",new String[]{Rules.normalize(login)}); return newCode;
    }
    public List<Equipment> all() { return list(getReadableDatabase(),null,null); }
    public Equipment get(String id) { return get(getReadableDatabase(),id); }
    private Equipment get(SQLiteDatabase db,String id) { if(id==null)return null; List<Equipment> l=list(db,"id=?",new String[]{id}); return l.isEmpty()?null:l.get(0); }
    private List<Equipment> list(SQLiteDatabase db,String where,String[] args) {
        List<Equipment> result=new ArrayList<>();
        try(Cursor c=db.query("equipment",null,where,args,null,null,"updated DESC")) {
            while(c.moveToNext()) result.add(new Equipment(str(c,"id"),str(c,"inventory"),str(c,"name"),str(c,"category"),str(c,"location"),str(c,"responsible"),str(c,"status"),str(c,"notes"),c.getLong(c.getColumnIndexOrThrow("updated")),c.getBlob(c.getColumnIndexOrThrow("photo"))));
        }
        return result;
    }
    public boolean duplicate(String inventory,String id) {
        try(Cursor c=getReadableDatabase().rawQuery("SELECT id FROM equipment WHERE inventory_key=? AND id<>?",new String[]{Rules.normalize(inventory),id==null?"":id})) { return c.moveToFirst(); }
    }
    public void save(Equipment e,String actor) {
        if(!Rules.canEdit(role(actor))) throw new SecurityException("role");
        SQLiteDatabase db=getWritableDatabase(); db.beginTransaction();
        try {
            Equipment old=get(db,e.id);
            if(Rules.validate(e,old==null?null:old.status)!=Rules.Error.NONE) throw new IllegalArgumentException("validation");
            if(e.photo!=null&&e.photo.length>MAX_PHOTO_BYTES) throw new IllegalArgumentException("photo");
            e.updated=System.currentTimeMillis();
            if(old==null) db.insertOrThrow("equipment",null,values(e));
            else db.update("equipment",values(e),"id=?",new String[]{e.id});
            audit(db,e,old==null?"CREATE":old.status.equals(e.status)?"UPDATE":"STATUS",old==null?"":old.status,e.status,actor);
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }
    public boolean delete(String id,String actor) {
        if(!Rules.canDelete(role(actor))) throw new SecurityException("role");
        SQLiteDatabase db=getWritableDatabase(); db.beginTransaction();
        try { Equipment old=get(db,id); if(old==null)return false;
            audit(db,old,"DELETE",old.status,"",actor);
            db.delete("equipment","id=?",new String[]{id}); db.setTransactionSuccessful(); return true;
        } finally { db.endTransaction(); }
    }
    public static final class Event {
        public final String id,equipmentId,inventory,action,before,after,actor; public final long date;
        public Event(String id,String equipmentId,String inventory,String action,String before,String after,String actor,long date) {this.id=id;this.equipmentId=equipmentId;this.inventory=inventory;this.action=action;this.before=before;this.after=after;this.actor=actor;this.date=date;}
    }
    public List<Event> history(String equipmentId) { return history(getReadableDatabase(),equipmentId); }
    private List<Event> history(SQLiteDatabase db,String id) {
        List<Event> out=new ArrayList<>();
        try(Cursor c=db.query("history",null,id==null?null:"equipment_id=?",id==null?null:new String[]{id},null,null,"date DESC,rowid DESC")) {
            while(c.moveToNext()) out.add(new Event(str(c,"id"),str(c,"equipment_id"),str(c,"inventory"),str(c,"action"),str(c,"before_status"),str(c,"after_status"),str(c,"actor"),c.getLong(c.getColumnIndexOrThrow("date"))));
        } return out;
    }
    private void audit(SQLiteDatabase db,Equipment e,String action,String before,String after,String actor) {
        db.insertOrThrow("history",null,eventValues(new Event(UUID.randomUUID().toString(),e.id,e.inventory,action,before,after,actor,System.currentTimeMillis())));
    }
    private static ContentValues eventValues(Event e) { ContentValues v=new ContentValues(); v.put("id",e.id);v.put("equipment_id",e.equipmentId);v.put("inventory",e.inventory);v.put("action",e.action);v.put("before_status",e.before);v.put("after_status",e.after);v.put("actor",e.actor);v.put("date",e.date);return v; }
    private static ContentValues values(Equipment e) {
        ContentValues v=new ContentValues();v.put("id",e.id);v.put("inventory",e.inventory);v.put("inventory_key",Rules.normalize(e.inventory));v.put("name",e.name);v.put("category",e.category);v.put("location",e.location);v.put("responsible",e.responsible);v.put("status",e.status);v.put("notes",e.notes);v.put("updated",e.updated);v.put("photo",e.photo);return v;
    }
    private static String str(Cursor c,String col) {return c.getString(c.getColumnIndexOrThrow(col));}
    /** The demo API exchanges a complete catalog snapshot, never account credentials. */
    public JSONObject snapshot() throws JSONException {
        JSONArray items=new JSONArray(), events=new JSONArray();
        SQLiteDatabase db=getReadableDatabase(); db.beginTransaction();
        try {
            for(Equipment e:list(db,null,null)) items.put(new JSONObject().put("id",e.id).put("inventory",e.inventory).put("name",e.name).put("category",e.category).put("location",e.location).put("responsible",e.responsible).put("status",e.status).put("notes",e.notes).put("updated",e.updated).put("photo",e.photo==null?JSONObject.NULL:Base64.encodeToString(e.photo,Base64.NO_WRAP)));
            for(Event e:history(db,null)) events.put(new JSONObject().put("id",e.id).put("equipment_id",e.equipmentId).put("inventory",e.inventory).put("action",e.action).put("before",e.before).put("after",e.after).put("actor",e.actor).put("date",e.date));
            db.setTransactionSuccessful();
        } finally {db.endTransaction();}
        return new JSONObject().put("version",1).put("equipment",items).put("history",events);
    }
    /** Import is an explicitly confirmed full replacement. Failed validation rolls back. */
    public void restore(JSONObject payload,String actor) throws JSONException {
        if(!Rules.canDelete(role(actor))) throw new SecurityException("role");
        if(payload.getInt("version")!=1) throw new JSONException("version");
        JSONArray items=payload.getJSONArray("equipment"), events=payload.getJSONArray("history");
        if(items.length()>1000||events.length()>20000) throw new JSONException("size");
        SQLiteDatabase db=getWritableDatabase(); db.beginTransaction();
        try {
            db.delete("equipment",null,null);db.delete("history",null,null);
            for(int i=0;i<items.length();i++) {
                JSONObject j=items.getJSONObject(i);
                byte[] photo=j.isNull("photo")?null:Base64.decode(j.getString("photo"),Base64.DEFAULT);
                Equipment e=new Equipment(j.getString("id"),j.getString("inventory"),j.getString("name"),j.getString("category"),j.getString("location"),j.getString("responsible"),j.getString("status"),j.getString("notes"),j.getLong("updated"),photo);
                if(Rules.blank(e.id)||e.id.length()>100||Rules.validate(e,null)!=Rules.Error.NONE||(photo!=null&&photo.length>MAX_PHOTO_BYTES)) throw new JSONException("invalid equipment");
                db.insertOrThrow("equipment",null,values(e));
            }
            for(int i=0;i<events.length();i++) {
                JSONObject j=events.getJSONObject(i);
                Event e=new Event(j.getString("id"),j.getString("equipment_id"),j.getString("inventory"),j.getString("action"),j.getString("before"),j.getString("after"),j.getString("actor"),j.getLong("date"));
                if(!java.util.Arrays.asList("CREATE","UPDATE","STATUS","DELETE").contains(e.action) || (!e.before.isEmpty()&&!java.util.Arrays.asList(Rules.STATUSES).contains(e.before)) || (!e.after.isEmpty()&&!java.util.Arrays.asList(Rules.STATUSES).contains(e.after))) throw new JSONException("event");
                db.insertOrThrow("history",null,eventValues(e));
            }
            db.setTransactionSuccessful();
        } finally {db.endTransaction();}
    }
}
