package pathmaker.housings;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.campaign.CampaignUIAPI;
import com.fs.starfarer.api.campaign.CoreUITabId;
import com.fs.starfarer.api.campaign.listeners.CampaignUIRenderingListener;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.combat.ViewportAPI;
import com.fs.starfarer.api.ui.CustomPanelAPI;
import com.fs.starfarer.api.ui.UIPanelAPI;
import pathmaker.PathmakerShips;

/**
 * Install a non-interactive child panel alongside the native ship display.
 * A global campaign overlay can be obscured by the docked refit dialog, so the
 * slot redraw now runs in the same UI hierarchy as the ship itself.
 * All references and registrations are transient.
 */
public final class RefitSlotOverlay implements CampaignUIRenderingListener, EveryFrameScript {
    private boolean disabled;
    private boolean loggedAttach;
    private boolean loggedDraw;
    private UIPanelAPI display;
    private UIPanelAPI owner;
    private CustomPanelAPI overlay;

    public static boolean supportedVersion(String version) {
        return version != null && version.contains("0.98.5a-RC10");
    }

    public static boolean appliesTo(ShipHullSpecAPI hull, boolean moduleSelected) {
        return moduleSelected && PathmakerShips.isDetachableHull(hull);
    }

    @Override public boolean isDone() { return false; }
    @Override public boolean runWhilePaused() { return true; }
    @Override public void advance(float amount) { sync(); }
    @Override public void renderInUICoordsBelowUI(ViewportAPI viewport) {}
    @Override public void renderInUICoordsAboveUIAndTooltips(ViewportAPI viewport) {}
    @Override public void renderInUICoordsAboveUIBelowTooltips(ViewportAPI viewport) { sync(); }

    private UIPanelAPI currentDisplay() {
        if (Global.getSector() == null) return null;
        CampaignUIAPI ui = Global.getSector().getCampaignUI();
        if (ui == null || ui.getCurrentCoreTab() != CoreUITabId.REFIT
                || ui.isShowingMenu() || ui.isHideUI()) return null;
        if (!supportedVersion(Global.getSettings().getVersionString())
                && !supportedVersion(Global.getSettings().getGameVersion())) return null;
        return RC10RefitSlotRenderer.selectedDisplay(ui.getCore2());
    }

    private void sync() {
        if (disabled) return;
        try {
            UIPanelAPI next = currentDisplay();
            if (next == null || next.getParent() == null) {
                detach();
                return;
            }
            UIPanelAPI parent = next.getParent();
            if (next == display && parent == owner && overlay != null
                    && parent.getChildrenCopy2().contains(overlay)) return;
            detach();
            display = next;
            owner = parent;
            // Only one tiny, input-free panel. Its render callback draws the
            // original native widgets, clipped to the native display.
            overlay = Global.getSettings().createCustom(1f, 1f, new BaseCustomUIPanelPlugin() {
                @Override public void render(float alpha) { draw(alpha); }
            });
            owner.addComponent(overlay).inTL(0f, 0f);
            owner.bringComponentToTop(overlay);
            if (!loggedAttach) {
                loggedAttach = true;
                Global.getLogger(RefitSlotOverlay.class).info("Pathmaker refit slot overlay attached to native panel.");
            }
        } catch (RuntimeException | LinkageError failure) {
            disable(failure);
        }
    }

    private void draw(float alpha) {
        if (disabled || display == null) return;
        try {
            // Recheck on render as selections and weapon pickers can change
            // before the next campaign advance.
            if (currentDisplay() != display) return;
            int count = RC10RefitSlotRenderer.render(display, alpha);
            if (count > 0 && !loggedDraw) {
                loggedDraw = true;
                Global.getLogger(RefitSlotOverlay.class).info(
                        "Pathmaker refit slot overlay rendered " + count + " native controls.");
            }
        } catch (RuntimeException | LinkageError failure) {
            disable(failure);
        }
    }

    private void detach() {
        if (owner != null && overlay != null) owner.removeComponent(overlay);
        overlay = null;
        owner = null;
        display = null;
    }

    private void disable(Throwable failure) {
        disabled = true;
        // Do not edit the parent's child list from inside its render iteration.
        // The now-inert panel will be removed on the next load/refit rebuild.
        Global.getLogger(RefitSlotOverlay.class).warn(
                "Pathmaker refit overlay disabled; native refit remains available.", failure);
    }
}
