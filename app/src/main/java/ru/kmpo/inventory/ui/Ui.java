package ru.kmpo.inventory.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import ru.kmpo.inventory.R;
import ru.kmpo.inventory.domain.Rules;

final class Ui {
    static final int[] STATUS_LABELS={R.string.status_stock,R.string.status_active,R.string.status_repair,R.string.status_retired};
    static final int[] CAT_LABELS={R.string.cat_pc,R.string.cat_laptop,R.string.cat_monitor,R.string.cat_printer,R.string.cat_network,R.string.cat_other};
    static final int[] STATUS_BG={R.drawable.bg_stock,R.drawable.bg_active,R.drawable.bg_repair,R.drawable.bg_retired};
    static final int[] STATUS_COLORS={R.color.stock_text,R.color.active_text,R.color.repair_text,R.color.retired_text};
    private Ui(){}
    static int index(String[] arr,String value) {for(int i=0;i<arr.length;i++)if(arr[i].equals(value))return i;return -1;}
    static String status(Context c,String key) {int i=index(Rules.STATUSES,key);return c.getString(i<0?R.string.status_unknown:STATUS_LABELS[i]);}
    static String category(Context c,String key) {int i=index(Rules.CATEGORIES,key);return c.getString(i<0?R.string.cat_other:CAT_LABELS[i]);}
    static int role(String role) {if("ADMIN".equals(role))return R.string.role_admin;if("OPERATOR".equals(role))return R.string.role_operator;return R.string.role_guest;}
    static int action(String key) {switch(key){case "CREATE":return R.string.action_create;case "UPDATE":return R.string.action_update;case "STATUS":return R.string.action_status;case "DELETE":return R.string.action_delete;default:return R.string.not_set;}}
    static int icon(String key){switch(key){case "LAPTOP":return R.drawable.ic_laptop;case "PRINTER":return R.drawable.ic_printer;case "NETWORK":return R.drawable.ic_network;case "MONITOR":return R.drawable.ic_monitor;default:return R.drawable.ic_computer;}}
    static void badge(TextView v,String key){int i=index(Rules.STATUSES,key);if(i<0)i=0;v.setText(status(v.getContext(),key));v.setBackgroundResource(STATUS_BG[i]);v.setTextColor(ContextCompat.getColor(v.getContext(),STATUS_COLORS[i]));}
    static void photo(ImageView v,byte[] data,String category){Bitmap b=data==null?null:BitmapFactory.decodeByteArray(data,0,data.length);if(b==null)v.setImageResource(icon(category));else v.setImageBitmap(b);}
    static void spinner(Spinner v,int[] labels){Context c=v.getContext();String[] strings=new String[labels.length];for(int i=0;i<labels.length;i++)strings[i]=c.getString(labels[i]);ArrayAdapter<String> a=new ArrayAdapter<>(c,android.R.layout.simple_spinner_item,strings);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);v.setAdapter(a);}
    static String date(long time){return new SimpleDateFormat("dd.MM.yyyy HH:mm",Locale.getDefault()).format(new Date(time));}
    static String optional(Context c,String value){return Rules.blank(value)?c.getString(R.string.not_set):value;}
    static int error(Rules.Error e){switch(e){case INVENTORY:return R.string.err_inventory;case NAME:return R.string.err_name;case LOCATION:return R.string.err_location;case RESPONSIBLE:return R.string.err_responsible;case CATEGORY:return R.string.err_category;case STATUS:return R.string.err_status;case RETIRED:return R.string.err_retired;case LENGTH:return R.string.err_length;default:return R.string.err_save;}}
}
