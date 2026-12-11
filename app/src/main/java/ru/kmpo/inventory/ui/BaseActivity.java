package ru.kmpo.inventory.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewbinding.ViewBinding;
import ru.kmpo.inventory.R;
import ru.kmpo.inventory.data.InventoryDb;
import ru.kmpo.inventory.data.Session;

/** A Java equivalent of the backing property studied in laboratory 5. */
public abstract class BaseActivity<B extends ViewBinding> extends AppCompatActivity {
    private B _binding;
    protected InventoryDb db;
    protected Session session;
    protected abstract B inflate(LayoutInflater inflater);
    protected final B getBinding() {
        if (_binding == null) throw new IllegalStateException("ViewBinding is not available");
        return _binding;
    }
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        _binding=inflate(getLayoutInflater());
        setContentView(getBinding().getRoot());
        db=new InventoryDb(this); session=new Session(this);
    }
    protected String role() {return session.role(db);}
    protected boolean requireSession() {
        if(role()!=null)return true;
        goLogin();return false;
    }
    protected void goLogin() {
        Intent i=new Intent(this,LoginActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);startActivity(i);finish();
    }
    protected void open(Class<?> activity) {startActivity(new Intent(this,activity));}
    protected void openItem(Class<?> activity,String id) {Intent i=new Intent(this,activity);i.putExtra("id",id);startActivity(i);}
    protected void toast(int message) {Toast.makeText(this,message,Toast.LENGTH_SHORT).show();}
    protected void toast(String message) {Toast.makeText(this,message,Toast.LENGTH_LONG).show();}
    @Override protected void onDestroy() {if(db!=null)db.close();_binding=null;super.onDestroy();}
}
