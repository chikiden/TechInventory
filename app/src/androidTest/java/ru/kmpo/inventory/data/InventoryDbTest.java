package ru.kmpo.inventory.data;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import android.database.sqlite.SQLiteConstraintException;
import org.junit.*;
import org.junit.runner.RunWith;
import org.json.JSONObject;
import java.util.UUID;
import ru.kmpo.inventory.domain.Equipment;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class InventoryDbTest {
    private InventoryDb db;
    @Before public void setup(){db=new InventoryDb(InstrumentationRegistry.getInstrumentation().getTargetContext(),null);db.getWritableDatabase();}
    @After public void close(){db.close();}
    private Equipment sample(){return new Equipment(UUID.randomUUID().toString(),"TEST-001","Тестовый ПК","PC","101","","STOCK","",0,null);}
    @Test public void seedAndLogin(){assertEquals(6,db.all().size());assertEquals("ADMIN",db.authenticate("ADMIN","admin123"));assertNull(db.authenticate("admin","wrong"));}
    @Test public void crudAndHistory(){Equipment e=sample();db.save(e,"admin");assertEquals(7,db.all().size());assertEquals("STOCK",db.get(e.id).status);e.status="ACTIVE";e.responsible="Сотрудник";db.save(e,"admin");assertEquals("ACTIVE",db.get(e.id).status);assertEquals("STATUS",db.history(e.id).get(0).action);assertTrue(db.delete(e.id,"admin"));assertNull(db.get(e.id));assertEquals("DELETE",db.history(e.id).get(0).action);}
    @Test public void rejectsDuplicate(){Equipment e=sample();db.save(e,"admin");Equipment duplicate=sample();duplicate.inventory="test-001";assertTrue(db.duplicate(duplicate.inventory,duplicate.id));try{db.save(duplicate,"admin");fail();}catch(SQLiteConstraintException expected){}assertEquals(7,db.all().size());}
    @Test public void registerRecoverAndRoles(){String code=db.register("operator","secret1");assertEquals("OPERATOR",db.authenticate("operator","secret1"));assertNull(db.recover("operator","wrong","newpass"));assertNotNull(db.recover("operator",code,"newpass"));assertNull(db.authenticate("operator","secret1"));assertEquals("OPERATOR",db.authenticate("operator","newpass"));Equipment e=sample();db.save(e,"operator");try{db.delete(e.id,"operator");fail();}catch(SecurityException expected){}assertNotNull(db.get(e.id));}
    @Test public void guestCannotWrite(){try{db.save(sample(),"#guest");fail();}catch(SecurityException expected){}assertEquals(6,db.all().size());}
    @Test public void snapshotRoundtrip() throws Exception{Equipment e=sample();db.save(e,"admin");JSONObject snapshot=db.snapshot();db.delete(e.id,"admin");db.restore(snapshot,"admin");assertNotNull(db.get(e.id));assertEquals(7,db.all().size());assertEquals("CREATE",db.history(e.id).get(0).action);}
    @Test public void invalidSnapshotRollsBack() throws Exception{JSONObject snapshot=db.snapshot();snapshot.getJSONArray("equipment").getJSONObject(0).put("inventory","");try{db.restore(snapshot,"admin");fail();}catch(org.json.JSONException expected){}assertEquals(6,db.all().size());}
}
