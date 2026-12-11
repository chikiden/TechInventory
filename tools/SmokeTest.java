import ru.kmpo.inventory.domain.*;
public class SmokeTest {
    private static int count;
    private static void check(boolean value){if(!value)throw new AssertionError("check "+(count+1));count++;}
    private static Equipment sample(){return new Equipment("1","IT-1","Ноутбук","LAPTOP","Кабинет","","STOCK","",0,null);}
    public static void main(String[] args){
        Equipment e=sample();check(Rules.validate(e,null)==Rules.Error.NONE);
        e.inventory="";check(Rules.validate(e,null)==Rules.Error.INVENTORY);e=sample();
        e.name=" ";check(Rules.validate(e,null)==Rules.Error.NAME);e=sample();
        e.location="";check(Rules.validate(e,null)==Rules.Error.LOCATION);e=sample();
        e.status="ACTIVE";check(Rules.validate(e,null)==Rules.Error.RESPONSIBLE);e.responsible="Иванов";check(Rules.validate(e,null)==Rules.Error.NONE);
        check(Rules.validate(e,"RETIRED")==Rules.Error.RETIRED);e=sample();
        e.category="BAD";check(Rules.validate(e,null)==Rules.Error.CATEGORY);e=sample();e.status="BAD";check(Rules.validate(e,null)==Rules.Error.STATUS);e=sample();
        check(Rules.matches(e,"НОУТБУК"));check(!Rules.matches(e,"телефон"));check(Rules.canEdit("OPERATOR"));check(!Rules.canDelete("OPERATOR"));check(!Rules.canEdit("GUEST"));check(Rules.canDelete("ADMIN"));
        check(Rules.csv("a\"b").equals("\"a\"\"b\""));check(Rules.csv("=1+2").equals("\"'=1+2\""));
        check(Rules.validLogin("user_01"));check(!Rules.validLogin("ab"));check(!Rules.validPassword("12345"));check(Rules.validPassword("123456"));
        String salt=Passwords.token(16), hash=Passwords.hash("secret",salt);check(Passwords.verify("secret",salt,hash));check(!Passwords.verify("wrong",salt,hash));check(!hash.equals(Passwords.hash("secret",Passwords.token(16))));
        System.out.println("JVM smoke checks passed: "+count);
    }
}
