package ru.kmpo.inventory.ui;
import android.os.Bundle;
import android.view.LayoutInflater;
import ru.kmpo.inventory.databinding.ActivityAboutBinding;
public class AboutActivity extends BaseActivity<ActivityAboutBinding>{
    @Override protected ActivityAboutBinding inflate(LayoutInflater i){return ActivityAboutBinding.inflate(i);}
    @Override protected void onCreate(Bundle state){super.onCreate(state);getBinding().btnBack.setOnClickListener(v->finish());getBinding().btnFinish.setOnClickListener(v->finish());}
}
