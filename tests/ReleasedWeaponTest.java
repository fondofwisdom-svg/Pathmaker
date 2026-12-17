import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.loading.WeaponSlotAPI;
import java.util.*;
import java.lang.reflect.Method;

/** Tests the production weapon-state transfer with damaged and disabled API doubles. */
public final class ReleasedWeaponTest {
    private static int passed;
    private static void check(String label, boolean ok) {
        if (!ok) throw new AssertionError(label);
        System.out.println("PASS " + label); passed++;
    }
    private static final class Weapon {
        float health=0f, cooldown=3f, angle=42f;
        boolean disabled=true;
        int ammo=2, repairs=0;
        final WeaponAPI api;
        Weapon(String slotId, int maxAmmo) {
            WeaponSlotAPI slot=BugRegressionTest.proxy(WeaponSlotAPI.class,(n,a)->n.equals("getId")?slotId:null);
            api=BugRegressionTest.proxy(WeaponAPI.class,(n,a)->{
                switch(n) {
                    case "getSlot": return slot;
                    case "getId": return "test_missile";
                    case "getMaxHealth": return 100f;
                    case "getCurrHealth": return health;
                    case "isDisabled": return disabled;
                    case "repair": disabled=false; repairs++; break;
                    case "setCurrHealth": health=(Float)a[0]; break;
                    case "usesAmmo": return true;
                    case "getAmmo": return ammo;
                    case "getMaxAmmo": return maxAmmo;
                    case "setAmmo": ammo=(Integer)a[0]; break;
                    case "getCooldownRemaining": return cooldown;
                    case "setRemainingCooldownTo": cooldown=(Float)a[0]; break;
                    case "getCurrAngle": return angle;
                    case "setCurrAngle": angle=(Float)a[0]; break;
                } return null;
            });
        }
    }
    public static void main(String[] args) throws Exception {
        Weapon old=new Weapon("WS 001",10), replacement=new Weapon("WS 001",10), unmatched=new Weapon("WS 002",10);
        replacement.ammo=10; replacement.cooldown=0; replacement.angle=0;
        Map<String,WeaponAPI> source=Collections.singletonMap("WS 001",old.api);
        ShipAPI released=BugRegressionTest.proxy(ShipAPI.class,(n,a)->n.equals("getAllWeapons")?Arrays.asList(replacement.api,unmatched.api):null);
        Method copy=BugRegressionTest.method(BugRegressionTest.cls("martyrdom.Martyrdom"),"copyWeaponState",ShipAPI.class,Map.class);
        copy.invoke(null,released,source);
        check("matched weapon fully repaired and reactivated",replacement.health==100f&&!replacement.disabled&&replacement.repairs==1);
        check("remaining ammunition retained",replacement.ammo==2);
        check("cooldown and aim retained",replacement.cooldown==3f&&replacement.angle==42f);
        check("unmatched replacement weapon fully repaired",unmatched.health==100f&&!unmatched.disabled);
        check("attached weapon damage not modified",old.health==0f&&old.disabled&&old.repairs==0);
        old.ammo=20; copy.invoke(null,released,source);
        check("ammunition capped to replacement maximum",replacement.ammo==10);
        System.out.println("PASS ReleasedWeapon ("+passed+" assertions)");
    }
}
