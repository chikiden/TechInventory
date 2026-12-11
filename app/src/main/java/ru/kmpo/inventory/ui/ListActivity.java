package ru.kmpo.inventory.ui;
import android.os.Bundle;
import android.text.TextWatcher;
import android.text.Editable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import ru.kmpo.inventory.R;
import ru.kmpo.inventory.databinding.ActivityListBinding;
import ru.kmpo.inventory.databinding.RowEquipmentBinding;
import ru.kmpo.inventory.domain.Equipment;
import ru.kmpo.inventory.domain.Rules;
public class ListActivity extends BaseActivity<ActivityListBinding>{
    private final List<Equipment> visible=new ArrayList<>();
    private List<Equipment> items=new ArrayList<>();
    private final ItemAdapter adapter=new ItemAdapter();
    @Override protected ActivityListBinding inflate(LayoutInflater i){return ActivityListBinding.inflate(i);}
    @Override protected void onCreate(Bundle state){super.onCreate(state);if(!requireSession())return;ActivityListBinding b=getBinding();
        b.btnBack.setOnClickListener(v->finish());b.btnAdd.setOnClickListener(v->open(EditActivity.class));b.lvItems.setAdapter(adapter);
        Ui.spinner(b.spStatus,new int[]{R.string.filter_all,R.string.status_stock,R.string.status_active,R.string.status_repair,R.string.status_retired});
        Ui.spinner(b.spSort,new int[]{R.string.sort_updated,R.string.sort_name,R.string.sort_inventory});
        AdapterView.OnItemSelectedListener change=new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){filter();}public void onNothingSelected(AdapterView<?> p){}};
        b.spStatus.setOnItemSelectedListener(change);b.spSort.setOnItemSelectedListener(change);
        b.etSearch.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){filter();}public void afterTextChanged(Editable e){}});
        b.lvItems.setOnItemClickListener((p,v,pos,id)->openItem(DetailActivity.class,visible.get(pos).id));
    }
    @Override protected void onResume(){super.onResume();if(isFinishing()||!requireSession())return;items=db.all();getBinding().btnAdd.setVisibility(Rules.canEdit(role())?View.VISIBLE:View.GONE);filter();}
    private void filter(){ActivityListBinding b=getBinding();String query=b.etSearch.getText().toString();int status=b.spStatus.getSelectedItemPosition(),sort=b.spSort.getSelectedItemPosition();visible.clear();
        for(Equipment e:items)if((status<=0||Rules.STATUSES[status-1].equals(e.status))&&Rules.matches(e,query))visible.add(e);
        if(sort==1)visible.sort(Comparator.comparing(e->Rules.normalize(e.name)));else if(sort==2)visible.sort(Comparator.comparing(e->Rules.normalize(e.inventory)));else visible.sort(Comparator.comparingLong((Equipment e)->e.updated).reversed());
        adapter.notifyDataSetChanged();b.tvCount.setText(getString(R.string.found,visible.size()));b.tvEmpty.setVisibility(visible.isEmpty()?View.VISIBLE:View.GONE);
    }
    private class ItemAdapter extends BaseAdapter{
        @Override public int getCount(){return visible.size();}@Override public Object getItem(int position){return visible.get(position);}@Override public long getItemId(int position){return position;}
        @Override public View getView(int pos,View view,ViewGroup parent){RowEquipmentBinding r;if(view==null){r=RowEquipmentBinding.inflate(getLayoutInflater(),parent,false);view=r.getRoot();view.setTag(r);}else r=(RowEquipmentBinding)view.getTag();Equipment e=visible.get(pos);
            r.tvName.setText(e.name);r.tvSubtitle.setText(getString(R.string.item_sub,e.inventory,Ui.category(ListActivity.this,e.category)));r.tvLocation.setText(e.location);r.ivIcon.setImageResource(Ui.icon(e.category));Ui.badge(r.tvStatus,e.status);return view;}
    }
}
