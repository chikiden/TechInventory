package ru.kmpo.inventory.ui;
import android.app.Activity;
import android.content.Intent;
import android.database.sqlite.SQLiteConstraintException;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import androidx.appcompat.app.AlertDialog;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.UUID;
import ru.kmpo.inventory.R;
import ru.kmpo.inventory.databinding.ActivityEditBinding;
import ru.kmpo.inventory.domain.Equipment;
import ru.kmpo.inventory.domain.Rules;
public class EditActivity extends BaseActivity<ActivityEditBinding>{
    private static final int GALLERY=201,CAMERA=202;
    private Equipment original;
    private String id;
    private byte[] photo;
    @Override protected ActivityEditBinding inflate(LayoutInflater i){return ActivityEditBinding.inflate(i);}
    @Override protected void onCreate(Bundle state){super.onCreate(state);if(!requireSession())return;if(!Rules.canEdit(role())){toast(R.string.access_denied);finish();return;}
        String requested=getIntent().getStringExtra("id");original=db.get(requested);
        if(requested!=null&&original==null){toast(R.string.not_found);finish();return;}
        id=original!=null?original.id:state!=null?state.getString("id"):UUID.randomUUID().toString();
        ActivityEditBinding b=getBinding();b.tvTitle.setText(original==null?R.string.add_title:R.string.edit_title);Ui.spinner(b.spStatus,Ui.STATUS_LABELS);Ui.spinner(b.spCategory,Ui.CAT_LABELS);
        if(original!=null){b.etInventory.setText(original.inventory);b.etName.setText(original.name);b.etLocation.setText(original.location);b.etResponsible.setText(original.responsible);b.etNotes.setText(original.notes);b.spStatus.setSelection(Ui.index(Rules.STATUSES,original.status));b.spCategory.setSelection(Ui.index(Rules.CATEGORIES,original.category));photo=original.photo;}
        if(state!=null)photo=state.getByteArray("photo");updatePhoto();
        b.btnBack.setOnClickListener(v->closeEditor());b.btnSave.setOnClickListener(v->save());b.btnRemovePhoto.setOnClickListener(v->{photo=null;updatePhoto();});
        b.btnGallery.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);try{startActivityForResult(i,GALLERY);}catch(Exception e){toast(R.string.photo_error);}});
        b.btnCamera.setOnClickListener(v->{Intent i=new Intent(MediaStore.ACTION_IMAGE_CAPTURE);try{startActivityForResult(i,CAMERA);}catch(Exception e){toast(R.string.camera_error);}});
    }
    private Equipment readForm(){ActivityEditBinding b=getBinding();int category=Math.max(0,b.spCategory.getSelectedItemPosition()),status=Math.max(0,b.spStatus.getSelectedItemPosition());return new Equipment(id,b.etInventory.getText().toString().trim(),b.etName.getText().toString().trim(),Rules.CATEGORIES[category],b.etLocation.getText().toString().trim(),b.etResponsible.getText().toString().trim(),Rules.STATUSES[status],b.etNotes.getText().toString().trim(),0,photo);}
    private void save(){ActivityEditBinding b=getBinding();Equipment e=readForm();Rules.Error error=Rules.validate(e,original==null?null:original.status);if(error!=Rules.Error.NONE){int msg=Ui.error(error);switch(error){case INVENTORY:b.etInventory.setError(getString(msg));break;case NAME:b.etName.setError(getString(msg));break;case LOCATION:b.etLocation.setError(getString(msg));break;case RESPONSIBLE:b.etResponsible.setError(getString(msg));break;default:break;}toast(msg);return;}
        if(db.duplicate(e.inventory,id)){b.etInventory.setError(getString(R.string.err_duplicate));return;}
        try{db.save(e,session.login());toast(R.string.saved);finish();}catch(SQLiteConstraintException ex){b.etInventory.setError(getString(R.string.err_duplicate));}catch(Exception ex){toast(R.string.err_save);}}
    private void closeEditor(){if(isFinishing()||id==null){finish();return;}Equipment e=readForm();boolean dirty=original==null?!e.inventory.isEmpty()||!e.name.isEmpty()||!e.location.isEmpty()||!e.responsible.isEmpty()||!e.notes.isEmpty()||photo!=null||!e.status.equals(Rules.STATUSES[0])||!e.category.equals(Rules.CATEGORIES[0]):!e.inventory.equals(original.inventory)||!e.name.equals(original.name)||!e.location.equals(original.location)||!e.responsible.equals(original.responsible)||!e.notes.equals(original.notes)||!e.status.equals(original.status)||!e.category.equals(original.category)||!Arrays.equals(photo,original.photo);
        if(!dirty){finish();return;}new AlertDialog.Builder(this).setTitle(R.string.warning_close).setNegativeButton(R.string.keep_editing,null).setPositiveButton(R.string.discard,(d,w)->finish()).show();}
    @Override public void onBackPressed(){closeEditor();}
    private void updatePhoto(){ActivityEditBinding b=getBinding();Ui.photo(b.ivPhoto,photo,original==null?"PC":original.category);b.btnRemovePhoto.setVisibility(photo==null?View.GONE:View.VISIBLE);}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(result!=Activity.RESULT_OK||data==null)return;try{
        Bitmap bitmap=null;
        if(request==GALLERY&&data.getData()!=null){Uri uri=data.getData();BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;try(InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,opts);}if(opts.outWidth<=0||opts.outHeight<=0)throw new IllegalArgumentException();opts.inSampleSize=1;while(Math.max(opts.outWidth,opts.outHeight)/opts.inSampleSize>1024)opts.inSampleSize*=2;opts.inJustDecodeBounds=false;try(InputStream in=getContentResolver().openInputStream(uri)){bitmap=BitmapFactory.decodeStream(in,null,opts);}}
        else if(request==CAMERA&&data.getExtras()!=null){Object value=data.getExtras().get("data");if(value instanceof Bitmap)bitmap=(Bitmap)value;}else return;
        if(bitmap==null)throw new IllegalArgumentException();
        int max=Math.max(bitmap.getWidth(),bitmap.getHeight());if(max>720)bitmap=Bitmap.createScaledBitmap(bitmap,Math.max(1,bitmap.getWidth()*720/max),Math.max(1,bitmap.getHeight()*720/max),true);
        ByteArrayOutputStream out=new ByteArrayOutputStream();int quality=85;do{out.reset();bitmap.compress(Bitmap.CompressFormat.JPEG,quality,out);quality-=15;}while(out.size()>160*1024&&quality>=10);
        if(out.size()>160*1024||out.size()==0)throw new IllegalArgumentException();photo=out.toByteArray();updatePhoto();
    }catch(Exception e){toast(R.string.photo_error);}}
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putString("id",id);out.putByteArray("photo",photo);}
}
