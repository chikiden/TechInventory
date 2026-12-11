package ru.kmpo.inventory.ui;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import androidx.appcompat.app.AlertDialog;
import org.json.JSONObject;
import ru.kmpo.inventory.R;
import ru.kmpo.inventory.databinding.ActivitySyncBinding;
import ru.kmpo.inventory.data.InventoryDb;
import ru.kmpo.inventory.data.SyncClient;
import ru.kmpo.inventory.domain.Rules;
public class SyncActivity extends BaseActivity<ActivitySyncBinding>{
    private SharedPreferences prefs;
    private boolean busy;
    @Override protected ActivitySyncBinding inflate(LayoutInflater i){return ActivitySyncBinding.inflate(i);}
    @Override protected void onCreate(Bundle state){super.onCreate(state);if(!requireSession())return;if(!Rules.canDelete(role())){toast(R.string.access_denied);finish();return;}
        prefs=getSharedPreferences("settings",MODE_PRIVATE);ActivitySyncBinding b=getBinding();b.etServer.setText(prefs.getString("endpoint","http://10.0.2.2:8765"));b.etKey.setText("");long last=prefs.getLong("last_sync",0);if(last>0)b.tvResult.setText(getString(R.string.last_sync,Ui.date(last)));
        b.btnBack.setOnClickListener(v->{if(!busy)finish();});b.btnUpload.setOnClickListener(v->confirm(true));b.btnDownload.setOnClickListener(v->confirm(false));}
    private void confirm(boolean upload){if(busy)return;ActivitySyncBinding b=getBinding();String endpoint=b.etServer.getText().toString().trim(),key=b.etKey.getText().toString().trim();if(endpoint.isEmpty()||key.isEmpty()){toast(R.string.sync_key_required);return;}
        new AlertDialog.Builder(this).setTitle(R.string.sync_confirm).setMessage(upload?R.string.sync_confirm_upload:R.string.sync_confirm_download).setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.ok,(d,w)->runSync(endpoint,key,upload)).show();}
    private void runSync(String endpoint,String key,boolean upload){if(busy||!Rules.canDelete(role()))return;String actor=session.login();busy=true;ActivitySyncBinding b=getBinding();b.btnUpload.setEnabled(false);b.btnDownload.setEnabled(false);b.btnBack.setEnabled(false);b.tvResult.setText(R.string.sync_pending);prefs.edit().putString("endpoint",endpoint).apply();
        new Thread(()->{String error=null;try(InventoryDb worker=new InventoryDb(getApplicationContext())){JSONObject response=SyncClient.exchange(endpoint,key,upload?worker.snapshot():null);if(!upload)worker.restore(response,actor);prefs.edit().putLong("last_sync",System.currentTimeMillis()).apply();}catch(Exception e){error=e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();}final String result=error;runOnUiThread(()->{if(isDestroyed()||isFinishing())return;busy=false;ActivitySyncBinding binding=getBinding();binding.btnUpload.setEnabled(true);binding.btnDownload.setEnabled(true);binding.btnBack.setEnabled(true);binding.tvResult.setText(result==null?getString(R.string.sync_ok):getString(R.string.sync_error,result));});},"inventory-sync").start();}
    @Override public void onBackPressed(){if(!busy)super.onBackPressed();}
}
