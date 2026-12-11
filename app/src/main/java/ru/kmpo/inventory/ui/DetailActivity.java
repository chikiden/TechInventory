package ru.kmpo.inventory.ui;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import androidx.appcompat.app.AlertDialog;
import ru.kmpo.inventory.R;
import ru.kmpo.inventory.databinding.ActivityDetailBinding;
import ru.kmpo.inventory.domain.Equipment;
import ru.kmpo.inventory.domain.Rules;
public class DetailActivity extends BaseActivity<ActivityDetailBinding>{
    private String id;
    @Override protected ActivityDetailBinding inflate(LayoutInflater i){return ActivityDetailBinding.inflate(i);}
    @Override protected void onCreate(Bundle state){super.onCreate(state);if(!requireSession())return;id=getIntent().getStringExtra("id");ActivityDetailBinding b=getBinding();b.btnBack.setOnClickListener(v->finish());b.btnEdit.setOnClickListener(v->openItem(EditActivity.class,id));b.btnHistory.setOnClickListener(v->openItem(HistoryActivity.class,id));b.btnDelete.setOnClickListener(v->new AlertDialog.Builder(this).setTitle(R.string.delete_title).setMessage(R.string.delete_message).setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.delete,(d,w)->{if(!Rules.canDelete(role())){toast(R.string.access_denied);return;}if(db.delete(id,session.login()))toast(R.string.deleted);finish();}).show());}
    @Override protected void onResume(){super.onResume();if(isFinishing()||!requireSession())return;Equipment e=db.get(id);if(e==null){toast(R.string.not_found);finish();return;}ActivityDetailBinding b=getBinding();b.tvName.setText(e.name);Ui.badge(b.tvStatus,e.status);Ui.photo(b.ivPhoto,e.photo,e.category);b.tvData.setText(getString(R.string.detail_data,e.inventory,Ui.category(this,e.category),e.location,Ui.optional(this,e.responsible),Ui.optional(this,e.notes),Ui.date(e.updated)));b.btnEdit.setVisibility(Rules.canEdit(role())?View.VISIBLE:View.GONE);b.btnDelete.setVisibility(Rules.canDelete(role())?View.VISIBLE:View.GONE);}
}
