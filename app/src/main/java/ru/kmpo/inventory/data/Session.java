package ru.kmpo.inventory.data;
import android.content.Context;
import android.content.SharedPreferences;
public class Session {
    private final SharedPreferences prefs;
    public Session(Context c) {prefs=c.getSharedPreferences("session",Context.MODE_PRIVATE);}
    public void login(String login) {prefs.edit().putString("login",login).apply();}
    public void guest() {login("#guest");}
    public String login() {return prefs.getString("login",null);}
    public String role(InventoryDb db) {String login=login();return "#guest".equals(login)?"GUEST":db.role(login);}
    public void logout() {prefs.edit().clear().apply();}
}
