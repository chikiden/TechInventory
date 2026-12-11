package ru.kmpo.inventory.ui;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.content.Intent;
import ru.kmpo.inventory.R;
import ru.kmpo.inventory.databinding.ActivityLoginBinding;
import ru.kmpo.inventory.domain.Rules;
public class LoginActivity extends BaseActivity<ActivityLoginBinding> {
    @Override protected ActivityLoginBinding inflate(LayoutInflater i){return ActivityLoginBinding.inflate(i);}
    @Override protected void onCreate(Bundle state){super.onCreate(state);if(role()!=null){enter();return;}
        ActivityLoginBinding b=getBinding();
        b.btnLogin.setOnClickListener(v->{String login=b.etLogin.getText().toString().trim();String password=b.etPassword.getText().toString();
            if(db.authenticate(login,password)==null){b.etPassword.setError(getString(R.string.err_login));return;}session.login(Rules.normalize(login));enter();});
        b.btnGuest.setOnClickListener(v->{session.guest();enter();});
        b.btnRegister.setOnClickListener(v->open(RegisterActivity.class));b.btnForgot.setOnClickListener(v->open(RecoveryActivity.class));b.btnAbout.setOnClickListener(v->open(AboutActivity.class));
    }
    private void enter(){Intent i=new Intent(this,MainActivity.class);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);startActivity(i);finish();}
}
