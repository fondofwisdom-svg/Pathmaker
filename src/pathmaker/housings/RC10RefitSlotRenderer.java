package pathmaker.housings;

import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.ui.UIComponentAPI;
import com.fs.starfarer.api.ui.UIPanelAPI;
import com.fs.starfarer.api.ui.PositionAPI;
import com.fs.starfarer.coreui.refit.G;
import com.fs.starfarer.coreui.refit.classsuper;
import com.fs.starfarer.ui.o0O0;
import com.fs.starfarer.ui.newui.oOOo;
import com.fs.starfarer.util.o0oO;
import org.lwjgl.opengl.GL11;

/** RC10 native UI bridge; no changes to game classes or weapon slots. */
final class RC10RefitSlotRenderer {
    private RC10RefitSlotRenderer() {}

    static UIPanelAPI selectedDisplay(UIPanelAPI root) {
        if (!(root instanceof oOOo)) return null;
        G tab = findRefitTab(((oOOo) root).getCurrentTab());
        if (tab == null || tab.getParentData() == null || tab.getRefitPanel() == null
                || tab.getRefitPanel().getShipDisplay() == null
                || tab.getRefitPanel().getShipDisplay().isShowingDialog()) return null;
        FleetMemberAPI member = tab.getRefitPanel().getMember();
        if (member == null || !RefitSlotOverlay.appliesTo(member.getHullSpec(), true)) return null;
        return tab.getRefitPanel().getShipDisplay();
    }

    /** Repaint native controls in the refit panel's own layer, after its hull. */
    static int render(UIPanelAPI display, float alpha) {
        PositionAPI position = display.getPosition();
        if (position == null || position.getWidth() <= 0f || position.getHeight() <= 0f
                || display.getOpacity() <= 0f || alpha <= 0f) return 0;
        int rendered = 0;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT |
                GL11.GL_CURRENT_BIT | GL11.GL_LINE_BIT | GL11.GL_SCISSOR_BIT);
        try {
            o0oO.o00000((int) position.getX(), (int) position.getY(),
                    (int) position.getWidth(), (int) position.getHeight());
            try {
                for (UIComponentAPI child : display.getChildrenCopy2()) {
                    if (child instanceof o0O0 && ((o0O0) child).getRenderer() instanceof classsuper) {
                        child.render(alpha * display.getOpacity());
                        rendered++;
                    }
                }
            } finally {
                o0oO.o00000();
            }
        } finally {
            GL11.glPopAttrib();
        }
        return rendered;
    }

    private static G findRefitTab(UIPanelAPI panel) {
        if (panel == null || panel.getOpacity() <= 0f) return null;
        if (panel instanceof G) return (G) panel;
        for (UIComponentAPI child : panel.getChildrenCopy2()) {
            if (!(child instanceof UIPanelAPI)) continue;
            G result = findRefitTab((UIPanelAPI) child);
            if (result != null) return result;
        }
        return null;
    }
}
