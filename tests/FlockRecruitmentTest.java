import pathmaker.campaign.FlockRecruitment;
import com.fs.starfarer.api.impl.campaign.ids.Factions;

public class FlockRecruitmentTest {
    private static int count;
    private static void check(int actual, int expected, String label) {
        if (actual != expected) throw new AssertionError(label + ": " + actual + " != " + expected);
        count++;
        System.out.println("PASS " + label);
    }
    public static void main(String[] args) {
        check(FlockRecruitment.colonyRate(Factions.LUDDIC_PATH,false),5,"Path colony rate");
        check(FlockRecruitment.colonyRate(Factions.LUDDIC_CHURCH,false),3,"Church colony rate");
        check(FlockRecruitment.colonyRate(Factions.PLAYER,false),3,"Player faction rate");
        check(FlockRecruitment.colonyRate(Factions.INDEPENDENT,true),3,"Player-owned market rate");
        check(FlockRecruitment.colonyRate(Factions.INDEPENDENT,false),1,"Other populated market rate");
        check(FlockRecruitment.boundedRecruitment(-.51f,5,400),0,"Hostile reputation");
        check(FlockRecruitment.boundedRecruitment(-.5f,5,400),0,"Exactly hostile threshold");
        check(FlockRecruitment.boundedRecruitment(-.49f,5,400),5,"Just above hostile threshold");
        check(FlockRecruitment.boundedRecruitment(0f,5,400),5,"Neutral reputation");
        check(FlockRecruitment.boundedRecruitment(.5f,5,400),5,"Positive reputation");
        check(FlockRecruitment.boundedRecruitment(.75f,0,400),0,"Empty system rate");
        check(FlockRecruitment.boundedRecruitment(.75f,5,2),2,"Crew capacity clamp");
        check(FlockRecruitment.boundedRecruitment(.75f,5,0),0,"Full fleet capacity");
        System.out.println("TOTAL " + count + " recruitment assertions passed");
    }
}
