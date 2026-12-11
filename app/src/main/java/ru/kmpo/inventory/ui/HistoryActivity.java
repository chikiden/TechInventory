package ru.kmpo.inventory.ui;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import java.util.ArrayList;
import java.util.List;
import ru.kmpo.inventory.R;
import ru.kmpo.inventory.databinding.ActivityHistoryBinding;
import ru.kmpo.inventory.databinding.RowEventBinding;
import ru.kmpo.inventory.data.InventoryDb;
public class HistoryActivity extends BaseActivity<ActivityHistoryBinding>{
    private List<InventoryDb.Event> events=new ArrayList<>();
    private String id;
    @Override protected ActivityHistoryBinding inflate(LayoutInflater i){return ActivityHistoryBinding.inflate(i);}
    @Override protected void onCreate(Bundle state){super.onCreate(state);if(!requireSession())return;id=getIntent().getStringExtra("id");ActivityHistoryBinding b=getBinding();b.btnBack.setOnClickListener(v->finish());}
    @Override protected void onResume(){super.onResume();if(isFinishing()||!requireSession())return;ActivityHistoryBinding b=getBinding();events=db.history(id);b.tvScope.setText(id==null?getString(R.string.history_all):events.isEmpty()?getString(R.string.no_history):events.get(0).inventory);b.tvEmpty.setVisibility(events.isEmpty()?View.VISIBLE:View.GONE);b.lvHistory.setAdapter(new EventAdapter());}
    private class EventAdapter extends BaseAdapter{
        public int getCount(){return events.size();}public Object getItem(int p){return events.get(p);}public long getItemId(int p){return p;}
        public View getView(int p,View v,ViewGroup parent){RowEventBinding r;if(v==null){r=RowEventBinding.inflate(getLayoutInflater(),parent,false);v=r.getRoot();v.setTag(r);}else r=(RowEventBinding)v.getTag();InventoryDb.Event e=events.get(p);r.tvTitle.setText(getString(R.string.event_title,e.inventory,getString(Ui.action(e.action))));r.tvData.setText(getString(R.string.event_data,Ui.date(e.date),e.actor,Ui.status(HistoryActivity.this,e.before),Ui.status(HistoryActivity.this,e.after)));return v;}
    }
}
