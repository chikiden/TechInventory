package ru.kmpo.inventory.ui;
import android.os.Bundle;
import android.view.LayoutInflater;
import androidx.appcompat.app.AlertDialog;
import ru.kmpo.inventory.R;
import ru.kmpo.inventory.databinding.ActivityRecoveryBinding;
import ru.kmpo.inventory.domain.Rules;
public class RecoveryActivity extends BaseActivity<ActivityRecoveryBinding>{
    private String pendingCode;
    @Override protected ActivityRecoveryBinding inflate(LayoutInflater i){return ActivityRecoveryBinding.inflate(i);}
    @Override protected void onCreate(Bundle state){super.onCreate(state);ActivityRecoveryBinding b=getBinding();b.btnBack.setOnClickListener(v->finish());
        b.btnReset.setOnClickListener(v->{String login=b.etLogin.getText().toString().trim(),password=b.etPassword.getText().toString();
            if(!Rules.validLogin(login)||!Rules.validPassword(password)){toast(R.string.err_credentials);return;}
            if(!password.equals(b.etConfirm.getText().toString())){b.etConfirm.setError(getString(R.string.err_passwords));return;}
            pendingCode=db.recover(login,b.etCode.getText().toString(),password);
            if(pendingCode==null){toast(R.string.err_recovery);return;}toast(R.string.password_changed);showCode();});
        if(state!=null){pendingCode=state.getString("code");if(pendingCode!=null)showCode();}
    }
    private void showCode(){new AlertDialog.Builder(this).setTitle(R.string.recovery_code_title).setMessage(getString(R.string.recovery_code_message,pendingCode)).setCancelable(false).setPositiveButton(R.string.ok,(d,w)->{pendingCode=null;finish();}).show();}
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putString("code",pendingCode);}
}
