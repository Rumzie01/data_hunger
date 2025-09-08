package com.data_hunger;

import com.google.common.base.MoreObjects;
import com.google.inject.Inject;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.inject.Named;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameTick;
import net.runelite.client.RuneLiteProperties;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

public class DataHungerPanel extends PluginPanel
{
    // Header (kept)
    private final JLabel versionLabel = new JLabel();
    private final JLabel panelHeader = new JLabel();
    // Player/location labels
    private final JLabel worldCoordsLabel   = new JLabel("-");
    private final JLabel planeLabel         = new JLabel("-");
    private final JLabel regionIdLabel      = new JLabel("-");
    private final JLabel regionXYLabel      = new JLabel("-");
    private final JLabel sceneXYLabel       = new JLabel("-");
    private final JLabel localXYLabel       = new JLabel("-");
    private final JLabel orientationLabel   = new JLabel("-");
    private final JLabel animLabel          = new JLabel("-");
    private final JLabel poseLabel          = new JLabel("-");
    private final JLabel energyLabel        = new JLabel("-");
    private final JLabel weightLabel        = new JLabel("-");
    private final JLabel worldLabel         = new JLabel("-");
    private final JLabel instancedLabel     = new JLabel("-");
    private final JLabel interactingLabel   = new JLabel("-");

    @Inject private Client client;
    @Inject private EventBus eventBus;
    @Inject @Named("runelite.version") private String runeliteVersion;

    public void init()
    {
        setLayout(new BorderLayout());
        setBackground(ColorScheme.DARK_GRAY_COLOR);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        final JPanel content = new JPanel(new GridLayout(0, 1, 0, 6));
        content.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        content.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Fonts
        panelHeader.setFont(FontManager.getRunescapeSmallFont());
        versionLabel.setFont(FontManager.getRunescapeSmallFont());
        worldCoordsLabel.setFont(FontManager.getRunescapeSmallFont());
        planeLabel.setFont(FontManager.getRunescapeSmallFont());
        regionIdLabel.setFont(FontManager.getRunescapeSmallFont());
        regionXYLabel.setFont(FontManager.getRunescapeSmallFont());
        sceneXYLabel.setFont(FontManager.getRunescapeSmallFont());
        localXYLabel.setFont(FontManager.getRunescapeSmallFont());
        orientationLabel.setFont(FontManager.getRunescapeSmallFont());
        animLabel.setFont(FontManager.getRunescapeSmallFont());
        poseLabel.setFont(FontManager.getRunescapeSmallFont());
        energyLabel.setFont(FontManager.getRunescapeSmallFont());
        weightLabel.setFont(FontManager.getRunescapeSmallFont());
        worldLabel.setFont(FontManager.getRunescapeSmallFont());
        instancedLabel.setFont(FontManager.getRunescapeSmallFont());
        interactingLabel.setFont(FontManager.getRunescapeSmallFont());

        // Static version header (same idea as before)
        String launcherVersion = MoreObjects.firstNonNull(RuneLiteProperties.getLauncherVersion(), "Unknown");
        String engineVer = String.format("Rev %d", client.getRevision());
        versionLabel.setText(html(
                "RuneLite: ", runeliteVersion,
                " | Launcher: ", launcherVersion,
                " | Oldschool: ", engineVer
        ));

        panelHeader.setText("DATA HUNGER ;) ");
        // Layout
        content.add(panelHeader);
        //content.add(versionLabel);
        content.add(kv("World coords", worldCoordsLabel));
        content.add(kv("Plane", planeLabel));
        content.add(kv("Region ID", regionIdLabel));
        content.add(kv("Region X,Y", regionXYLabel));
        content.add(kv("Scene X,Y", sceneXYLabel));
        content.add(kv("Local X,Y", localXYLabel));
        content.add(kv("Orientation", orientationLabel));
        content.add(kv("Animation", animLabel));
        content.add(kv("Pose", poseLabel));
        content.add(kv("Run energy", energyLabel));
        content.add(kv("Weight", weightLabel));
        content.add(kv("World", worldLabel));
        content.add(kv("Instanced", instancedLabel));
        content.add(kv("Interacting", interactingLabel));

        add(content, BorderLayout.NORTH);

        // Begin receiving ticks
        eventBus.register(this);

        // Initial fill
        refresh();
    }

    public void deinit()
    {
        if (eventBus != null)
        {
            eventBus.unregister(this);
        }
    }

    @Subscribe
    public void onGameTick(GameTick tick)
    {
        refresh();
    }

    private void refresh()
    {
        if (!SwingUtilities.isEventDispatchThread())
        {
            SwingUtilities.invokeLater(this::refresh);
            return;
        }

        // Defaults when unavailable
        worldCoordsLabel.setText("-");
        planeLabel.setText("-");
        regionIdLabel.setText("-");
        regionXYLabel.setText("-");
        sceneXYLabel.setText("-");
        localXYLabel.setText("-");
        orientationLabel.setText("-");
        animLabel.setText("-");
        poseLabel.setText("-");
        energyLabel.setText("-");
        weightLabel.setText("-");
        worldLabel.setText("-");
        instancedLabel.setText("-");
        interactingLabel.setText("-");

        final Player me = client.getLocalPlayer();
        if (me == null)
        {
            revalidate(); repaint();
            return;
        }

        // World & region info
        final WorldPoint wp = me.getWorldLocation();
        if (wp != null)
        {
            worldCoordsLabel.setText(wp.getX() + ", " + wp.getY());
            planeLabel.setText(Integer.toString(wp.getPlane()));
            regionIdLabel.setText(Integer.toString(wp.getRegionID()));
            regionXYLabel.setText(wp.getRegionX() + ", " + wp.getRegionY());

            // Scene coords (tile within current scene)
            int sceneX = wp.getX() - client.getBaseX();
            int sceneY = wp.getY() - client.getBaseY();
            sceneXYLabel.setText(sceneX + ", " + sceneY);
        }

        // Local coords (1 tile = 128 local units)
        final LocalPoint lp = me.getLocalLocation();
        if (lp != null)
        {
            localXYLabel.setText(lp.getX() + ", " + lp.getY());
        }

        // Orientation in degrees (orientation is 0-2047; 2048 units = 360°)
        int orient = me.getOrientation();
        int degrees = (int)Math.round((orient * 360.0) / 2048.0);
        orientationLabel.setText(degrees + "° (" + orient + ")");

        // Animations
        animLabel.setText(Integer.toString(me.getAnimation()));
        poseLabel.setText(Integer.toString(me.getPoseAnimation()));

        // Energy (0-10000 is 0.00%-100.00%)
        energyLabel.setText(String.format("%.2f%%", client.getEnergy() / 100.0));

        // Weight (kg)
        weightLabel.setText(client.getWeight() + " kg");

        // World & instanced
        int world = client.getWorld();
        worldLabel.setText(world > 0 ? Integer.toString(world) : "-");
        instancedLabel.setText(Boolean.toString(client.isInInstancedRegion()));

        // Interacting target
        Actor target = me.getInteracting();
        if (target != null)
        {
            String type = target.getName() != null ? target.getClass().getSimpleName() : "Actor";
            String name = target.getName() != null ? target.getName() : "(unknown)";
            interactingLabel.setText(name + " [" + type + "]");
        }

        revalidate();
        repaint();
    }

    // --- helpers ---

    /** Gray key on the left, value label on the right */
    private static JPanel kv(String key, JLabel value)
    {
        JPanel p = new JPanel(new BorderLayout(6, 0));
        p.setOpaque(true);
        p.setBackground(ColorScheme.DARKER_GRAY_COLOR);

        JLabel k = new JLabel(key + ":");
        k.setFont(FontManager.getRunescapeSmallFont());
        p.add(k, BorderLayout.WEST);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    /** Tiny helper for gray/white inline HTML like RuneLite’s panels */
    private static String html(String... parts)
    {
        StringBuilder sb = new StringBuilder("<html><body style='color:#a5a5a5'>");
        for (int i = 0; i < parts.length; i++)
        {
            if ((i & 1) == 0) sb.append(parts[i]); // key
            else sb.append("<span style='color:white'>").append(parts[i]).append("</span>");
        }
        sb.append("</body></html>");
        return sb.toString();
    }
}
