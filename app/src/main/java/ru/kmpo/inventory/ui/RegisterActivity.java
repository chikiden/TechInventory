package ru.kmpo.inventory.ui;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.database.sqlite.SQLiteConstraintException;
import androidx.appcompat.app.AlertDialog;
import ru.kmpo.inventory.R;
import ru.kmpo.inventory.databinding.ActivityRegisterBinding;
import ru.kmpo.inventory.domain.Rules;
public class RegisterActivity extends BaseActivity<ActivityRegisterBinding>{
    private String pendingCode;
    @Override protected ActivityRegisterBinding inflate(LayoutInflater i){return ActivityRegisterBinding.inflate(i);}
    @Override protected void onCreate(Bundle state){super.onCreate(state);ActivityRegisterBinding b=getBinding();b.btnBack.setOnClickListener(v->finish());
        b.btnRegister.setOnClickListener(v->{String login=b.etLogin.getText().toString().trim(),pass=b.etPassword.getText().toString();
            if(!Rules.validLogin(login)||!Rules.validPassword(pass)){toast(R.string.err_credentials);return;}
            if(!pass.equals(b.etConfirm.getText().toString())){b.etConfirm.setError(getString(R.string.err_passwords));return;}
            try{pendingCode=db.register(login,pass);showCode();}catch(SQLiteConstraintException e){b.etLogin.setError(getString(R.string.err_user_exists));}});
        if(state!=null){pendingCode=state.getString("code");if(pendingCode!=null)showCode();}
    }
    private void showCode(){new AlertDialog.Builder(this).setTitle(R.string.recovery_code_title).setMessage(getString(R.string.recovery_code_message,pendingCode)).setCancelable(false).setPositiveButton(R.string.ok,(d,w)->{pendingCode=null;finish();}).show();}
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putString("code",pendingCode);}
}
