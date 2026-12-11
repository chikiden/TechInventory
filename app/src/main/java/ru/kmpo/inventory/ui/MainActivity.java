package ru.kmpo.inventory.ui;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import ru.kmpo.inventory.R;
import ru.kmpo.inventory.databinding.ActivityMainBinding;
import ru.kmpo.inventory.domain.Equipment;
import ru.kmpo.inventory.domain.Rules;
import java.util.List;
public class MainActivity extends BaseActivity<ActivityMainBinding>{
    @Override protected ActivityMainBinding inflate(LayoutInflater i){return ActivityMainBinding.inflate(i);}
    @Override protected void onCreate(Bundle state){super.onCreate(state);if(!requireSession())return;
        ActivityMainBinding b=getBinding();b.btnAbout.setOnClickListener(v->open(AboutActivity.class));b.btnList.setOnClickListener(v->open(ListActivity.class));b.btnAdd.setOnClickListener(v->open(EditActivity.class));b.btnHistory.setOnClickListener(v->open(HistoryActivity.class));b.btnSettings.setOnClickListener(v->open(SettingsActivity.class));}
    @Override protected void onResume(){super.onResume();if(isFinishing()||!requireSession())return;ActivityMainBinding b=getBinding();String role=role();
        b.tvWelcome.setText(getString(R.string.welcome,"GUEST".equals(role)?getString(R.string.guest_name):session.login(),getString(Ui.role(role))));
        b.btnAdd.setVisibility(Rules.canEdit(role)?View.VISIBLE:View.GONE);b.tvGuest.setVisibility("GUEST".equals(role)?View.VISIBLE:View.GONE);
        List<Equipment> items=db.all();int[] counts=new int[4];for(Equipment e:items){int index=Ui.index(Rules.STATUSES,e.status);if(index>=0)counts[index]++;}
        b.tvTotal.setText(getString(R.string.total_fmt,items.size()));b.tvStock.setText(getString(R.string.total_fmt,counts[0]));b.tvActive.setText(getString(R.string.total_fmt,counts[1]));b.tvRepair.setText(getString(R.string.total_fmt,counts[2]));b.tvRetired.setText(getString(R.string.total_fmt,counts[3]));
    }
}
