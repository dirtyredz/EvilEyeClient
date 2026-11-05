import io.github.dirtyredz.evileyeclient.inventory.actionrail.ActionRailLayout;
import io.github.dirtyredz.evileyeclient.inventory.actionrail.ActionRailSettings;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.List;
import javax.imageio.ImageIO;

/** Headless review illustration using shipped rail geometry, not an in-game capture. */
public class ActionRailPreview {
    public static void main(String[] args) throws Exception {
        var image = new BufferedImage(1200, 840, BufferedImage.TYPE_INT_RGB);
        var g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(3, 3);
        g.setColor(new Color(0x17212c)); g.fillRect(0,0,400,280);
        g.setFont(new Font("SansSerif", Font.BOLD, 9));
        g.setColor(new Color(0xe2eaf3)); g.drawString("EVIL EYE CLIENT / INVENTORY ACTION RAIL",12,16);
        g.setFont(new Font("SansSerif",Font.PLAIN,6));
        g.setColor(new Color(0x9aaabb)); g.drawString("Java2D layout preview - 0.6.1 - all four actions available",12,26);
        var panel = new ActionRailLayout.Rect(108,44,176,166);
        var rail = ActionRailLayout.place(panel,new ActionRailLayout.Rect(0,0,400,280),4,ActionRailSettings.DEFAULT,List.of(),List.of()).orElseThrow();
        g.setColor(new Color(0xc6c6c6));g.fillRoundRect(panel.x(),panel.y(),panel.width(),panel.height(),4,4);
        g.setColor(new Color(0xffffff));g.drawLine(110,45,280,45);
        g.setFont(new Font("SansSerif",Font.PLAIN,7));g.setColor(new Color(0x333333));g.drawString("Chest",116,55);
        for(int y=0;y<3;y++)for(int x=0;x<9;x++)slot(g,116+x*18,62+y*18,(x+y)%4==0);
        g.setColor(new Color(0x333333));g.drawString("Inventory",116,125);
        for(int y=0;y<3;y++)for(int x=0;x<9;x++)slot(g,116+x*18,128+y*18,(x+y)%7==0);
        for(int x=0;x<9;x++)slot(g,116+x*18,186,x==0);
        String[] labels={"\u2193","\u2191","\u2261",""};
        for(int i=0;i<4;i++) {
            var r=rail.buttons().get(i);
            g.setColor(new Color(0x465564));g.fillRect(r.x(),r.y(),r.width(),r.height());
            g.setColor(new Color(0x8293a4));g.drawRect(r.x(),r.y(),r.width()-1,r.height()-1);
            g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",Font.BOLD,12));g.drawString(labels[i],r.x()+4,r.y()+13);
            if(i==3){g.drawRect(r.x()+5,r.y()+6,8,9);g.drawLine(r.x()+4,r.y()+4,r.x()+14,r.y()+4);g.drawLine(r.x()+7,r.y()+2,r.x()+11,r.y()+2);}
        }
        g.setColor(new Color(0x27394a));g.fillRoundRect(74,45,29,24,3,3);
        g.setColor(new Color(0x65d9cf));g.fillOval(83,48,9,9);
        g.setFont(new Font("SansSerif",Font.PLAIN,6));g.setColor(Color.WHITE);g.drawString("2:34",81,65);
        g.setColor(new Color(0x24313f));g.fillRoundRect(316,44,72,166,3,3);
        g.setColor(new Color(0xa5b7ca));g.drawString("EMI / JEI",323,55);
        for(int y=0;y<7;y++)for(int x=0;x<3;x++){g.setColor(new Color(0x405264));g.fillRect(323+x*20,62+y*19,16,16);}
        g.setColor(new Color(0x65d9cf));g.drawRect(rail.bounds().x()-1,rail.bounds().y()-1,rail.bounds().width()+1,rail.bounds().height()+1);
        g.setFont(new Font("SansSerif",Font.PLAIN,7));g.setColor(new Color(0xe2eaf3));
        g.drawString("To player / To storage / Sort / Trash",108,229);
        g.setColor(new Color(0x9aaabb));g.drawString("Exact viewer exclusion: (286, 44), 18 x 78 GUI pixels",108,241);
        g.drawString("Effects default left. Clipped or obstructed rail: hidden.",108,253);
        g.drawString("Operator actions remain in their existing inventory sidebar.",108,265);
        g.dispose(); Path target=Path.of(args[0]);Files.createDirectories(target.toAbsolutePath().getParent());ImageIO.write(image,"png",target.toFile());
    }
    private static void slot(Graphics2D g,int x,int y,boolean filled) {
        g.setColor(new Color(0x777777));g.fillRect(x,y,18,18);g.setColor(new Color(0xffffff));g.drawLine(x,y+17,x+17,y+17);g.drawLine(x+17,y,x+17,y+17);
        if(filled){g.setColor(new Color(0x7ba165));g.fillRect(x+4,y+4,10,10);g.setColor(new Color(0xb3d28d));g.fillRect(x+4,y+4,10,3);}
    }
}
