package ru.kmpo.inventory.ui;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import ru.kmpo.inventory.R;
import ru.kmpo.inventory.databinding.ActivitySettingsBinding;
import ru.kmpo.inventory.domain.Equipment;
import ru.kmpo.inventory.domain.Rules;
public class SettingsActivity extends BaseActivity<ActivitySettingsBinding>{
    private static final int EXPORT=301,NOTIFY=302;
    private static final int[] THEMES={AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,AppCompatDelegate.MODE_NIGHT_NO,AppCompatDelegate.MODE_NIGHT_YES};
    private SharedPreferences prefs;
    private boolean updatingSwitch;
    @Override protected ActivitySettingsBinding inflate(LayoutInflater i){return ActivitySettingsBinding.inflate(i);}
    @Override protected void onCreate(Bundle state){super.onCreate(state);if(!requireSession())return;ActivitySettingsBinding b=getBinding();prefs=getSharedPreferences("settings",MODE_PRIVATE);String role=role();
        b.tvProfile.setText(getString(R.string.welcome,"GUEST".equals(role)?getString(R.string.guest_name):session.login(),getString(Ui.role(role))));
        b.btnBack.setOnClickListener(v->finish());b.btnAbout.setOnClickListener(v->open(AboutActivity.class));b.btnLogout.setOnClickListener(v->{session.logout();goLogin();});
        b.btnSync.setVisibility(Rules.canDelete(role)?View.VISIBLE:View.GONE);b.btnSync.setOnClickListener(v->open(SyncActivity.class));
        b.btnExport.setVisibility(Rules.canEdit(role)?View.VISIBLE:View.GONE);b.btnExport.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/csv");i.putExtra(Intent.EXTRA_TITLE,getString(R.string.export_filename));try{startActivityForResult(i,EXPORT);}catch(Exception e){toast(R.string.export_error);}});
        Ui.spinner(b.spTheme,new int[]{R.string.theme_system,R.string.theme_light,R.string.theme_dark});int current=prefs.getInt("theme",THEMES[0]);int selected=0;for(int i=0;i<THEMES.length;i++)if(THEMES[i]==current)selected=i;b.spTheme.setSelection(selected);
        b.spTheme.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> parent,View view,int position,long id){int mode=THEMES[position];if(prefs.getInt("theme",THEMES[0])!=mode){prefs.edit().putInt("theme",mode).apply();AppCompatDelegate.setDefaultNightMode(mode);}}public void onNothingSelected(AdapterView<?> p){}});
        b.swReminder.setChecked(prefs.getBoolean("reminder",false));b.swReminder.setOnCheckedChangeListener((button,checked)->{if(updatingSwitch)return;if(checked&&Build.VERSION.SDK_INT>=33&&ContextCompat.checkSelfPermission(this,android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},NOTIFY);return;}setReminder(checked);});
    }
    private void setReminder(boolean enabled){prefs.edit().putBoolean("reminder",enabled).apply();ReminderReceiver.set(this,enabled);if(enabled)toast(R.string.reminder_enabled);}
    @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] results){super.onRequestPermissionsResult(code,permissions,results);if(code==NOTIFY){boolean allowed=results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED;updatingSwitch=true;getBinding().swReminder.setChecked(allowed);updatingSwitch=false;setReminder(allowed);if(!allowed)toast(R.string.reminder_denied);}}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request!=EXPORT||result!=Activity.RESULT_OK||data==null||data.getData()==null||!Rules.canEdit(role()))return;
        try(OutputStream out=getContentResolver().openOutputStream(data.getData())){if(out==null)throw new IllegalStateException();out.write(0xEF);out.write(0xBB);out.write(0xBF);StringBuilder csv=new StringBuilder(getString(R.string.csv_header)).append("\r\n");for(Equipment e:db.all()){String[] values={e.inventory,e.name,Ui.category(this,e.category),e.location,e.responsible,Ui.status(this,e.status),e.notes,Ui.date(e.updated)};for(int i=0;i<values.length;i++){if(i>0)csv.append(';');csv.append(Rules.csv(values[i]));}csv.append("\r\n");}out.write(csv.toString().getBytes(StandardCharsets.UTF_8));toast(R.string.export_ok);}catch(Exception e){toast(R.string.export_error);}}
}
