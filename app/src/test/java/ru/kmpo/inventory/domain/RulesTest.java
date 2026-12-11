package ru.kmpo.inventory.domain;
import org.junit.Test;
import static org.junit.Assert.*;
public class RulesTest {
    private Equipment valid(){return new Equipment("1","IT-100","Ноутбук","LAPTOP","Кабинет 101","","STOCK","",0,null);}
    @Test public void acceptsValid(){assertEquals(Rules.Error.NONE,Rules.validate(valid(),null));}
    @Test public void rejectsInvalidInventory(){Equipment e=valid();e.inventory="";assertEquals(Rules.Error.INVENTORY,Rules.validate(e,null));}
    @Test public void rejectsBlankName(){Equipment e=valid();e.name=" ";assertEquals(Rules.Error.NAME,Rules.validate(e,null));}
    @Test public void requiresLocation(){Equipment e=valid();e.location="";assertEquals(Rules.Error.LOCATION,Rules.validate(e,null));}
    @Test public void requiresResponsibleWhenActive(){Equipment e=valid();e.status="ACTIVE";assertEquals(Rules.Error.RESPONSIBLE,Rules.validate(e,null));e.responsible="Иванов";assertEquals(Rules.Error.NONE,Rules.validate(e,null));}
    @Test public void retiredCannotReturn(){Equipment e=valid();assertEquals(Rules.Error.RETIRED,Rules.validate(e,"RETIRED"));}
    @Test public void rejectsUnknownStatus(){Equipment e=valid();e.status="X";assertEquals(Rules.Error.STATUS,Rules.validate(e,null));}
    @Test public void rejectsUnknownCategory(){Equipment e=valid();e.category="X";assertEquals(Rules.Error.CATEGORY,Rules.validate(e,null));}
    @Test public void searchIsCaseInsensitive(){assertTrue(Rules.matches(valid(),"НОУТБУК"));assertFalse(Rules.matches(valid(),"принтер"));}
    @Test public void roles(){assertTrue(Rules.canEdit("OPERATOR"));assertFalse(Rules.canDelete("OPERATOR"));assertFalse(Rules.canEdit("GUEST"));assertTrue(Rules.canDelete("ADMIN"));}
    @Test public void csvEscapesQuotesAndFormula(){assertEquals("\"a\"\"b\"",Rules.csv("a\"b"));assertEquals("\"'=1+2\"",Rules.csv("=1+2"));}
    @Test public void validatesCredentials(){assertTrue(Rules.validLogin("user_01"));assertFalse(Rules.validLogin("a"));assertFalse(Rules.validPassword("12345"));assertTrue(Rules.validPassword("123456"));}
    @Test public void saltedPassword(){String salt=Passwords.token(16),hash=Passwords.hash("secret",salt);assertTrue(Passwords.verify("secret",salt,hash));assertFalse(Passwords.verify("wrong",salt,hash));assertNotEquals(hash,Passwords.hash("secret",Passwords.token(16)));}
}
