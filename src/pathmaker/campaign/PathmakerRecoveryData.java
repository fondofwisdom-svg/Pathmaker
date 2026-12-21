package pathmaker.campaign;

import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.SalvageSpecialInteraction.SalvageSpecialPlugin;
import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.special.ShipRecoverySpecial;

/** The introduction and recovery policy are custom; recovery handling is native. */
public final class PathmakerRecoveryData extends ShipRecoverySpecial.ShipRecoverySpecialData {
    public static final String[] INTRO = {
        "Your sensors officer reports an unusual contact drifting beyond the planet's orbit. Initial scans suggest several derelict vessels, but closer inspection reveals something far more peculiar: six ships joined together as a single colossal warship.",
        "Its battered hull bears the unmistakable markings of the Luddic Path. Weathered religious inscriptions adorn its armor, and monumental statues stand watch over silent gun batteries.",
        "A surviving data recorder identifies the vessel as the Pathmaker, the centerpiece of a crusade whose destination and ultimate fate remain unknown. The final recorded transmission contains neither a distress call nor a request for rescue, but a simple declaration of faith:",
        "Where there is no righteous path, one must be made.",
        "Against all reasonable expectations, the chief engineer believes the vessel can be restored to operational condition.",
        "Whether this is a blessing from Ludd or a terrible burden left by the dead remains to be seen."
    };

    public PathmakerRecoveryData() {
        super(null);
        guaranteeRecovery();
    }

    /** Also called for wrecks serialized before this policy was explicit. */
    public void guaranteeRecovery() {
        storyPointRecovery = Boolean.FALSE;
        notNowOptionExits = Boolean.TRUE;
    }

    @Override public SalvageSpecialPlugin createSpecialPlugin() {
        return new ShipRecoverySpecial() {
            @Override protected void addInitialText() {
                for (String paragraph : INTRO) addText(paragraph);
            }
        };
    }
}
