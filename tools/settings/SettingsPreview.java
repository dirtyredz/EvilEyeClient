import io.github.dirtyredz.evileyeclient.screens.settings.layout.SettingsLayout;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Headless review mock. Uses the shipped layout and the screen's row/control geometry. */
public final class SettingsPreview {
    private static Graphics2D graphics;
    private static void panel(int x,int y,int w,int h,int color){
        graphics.setColor(new Color(color));graphics.fillRoundRect(x,y,w,h,8,8);
    }
    private static void text(String text,int x,int y,int color){
        graphics.setColor(new Color(color));graphics.drawString(text,x,y+9);
    }
    private static void button(String label,int x,int y,int w,int h){
        panel(x,y,w,h,0x373631);
        text(label,x+(w-graphics.getFontMetrics().stringWidth(label))/2,y+(h-10)/2,0xe5e3df);
    }
    private static void render(int width,int height,Path output)throws Exception{
        var image=new BufferedImage(width*2,height*2,BufferedImage.TYPE_INT_RGB);
        graphics=image.createGraphics();graphics.scale(2,2);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,10));
        var layout=SettingsLayout.of(width,height);
        panel(0,0,width,height,0x101213);panel(8,8,width-16,height-16,0x1c1e1f);
        text("Evil Eye",20,24,0xdfad70);
        int searchX=Math.max(120,width-380),searchW=Math.min(width-136,364);
        panel(searchX,16,searchW,20,0x151718);text("Search all settings...",searchX+6,21,0xa8a5a1);
        panel(16,52,36,height-100,0x252625);
        for(int i=0;i<3;i++)button(new String[]{"C","T","E"}[i],20,60+i*36,28,28);
        button("P",20,168,28,20);
        int tabCount=layout.tabCapacity();
        button("‹",60,52,20,24);
        for(int i=0;i<Math.min(3,tabCount);i++)button(new String[]{"Effects","Health","Pickup"}[i],84+i*88,52,84,24);
        button("›",60+layout.tabs().width()-20,52,20,24);
        var list=layout.list();panel(list.x(),list.y(),list.width(),list.height(),0x252625);
        button("⌄ client / effects.hud",list.x()+8,list.y()+8,list.width()-16,20);
        String[] labels={"HUD renderer","Grow from right","* Horizontal offset","Vertical offset","Maximum columns","Maximum rows"};
        String[] values={"GUI_COMPACT ▾","ON","12","3","2","8"};
        int rowHeight=layout.rowHeight(false),y=list.y()+32;
        for(int i=0;i<labels.length&&y+rowHeight<=list.y()+list.height()-26;i++,y+=rowHeight){
            var row=layout.row(y,false);
            int x=list.x()+8,w=list.width()-16,cx=row.control().x(),cy=row.control().y();
            int cw=row.control().width();
            text(labels[i],x,y,i==2?0xdfad70:0xe5e3df);
            if(i>=2){
                int field=Math.min(70,cw/2);
                panel(cx,cy,cw-field-4,20,0x373631);
                graphics.setColor(new Color(0xdfad70));graphics.fillRect(cx+12,cy+4,3,12);
                panel(cx+cw-field,cy,field,20,0x111314);text(values[i],cx+cw-field+5,cy+5,0xe5e3df);
            }else button(values[i],cx,cy,cw,20);
            button("↺",x+w-26,cy,26,20);
        }
        button("↑",list.x()+8,list.y()+list.height()-24,48,20);
        button("↓",list.x()+60,list.y()+list.height()-24,48,20);
        var description=layout.description();
        if(description.height()>8){
            panel(description.x(),description.y(),description.width(),description.height(),0x252625);
            String[] lines={"Horizontal offset","client / effects.hud.offsetX","","Status-effect widgets.","In-world widgets.","Distance from the side edge.","","Unit: scaled GUI pixels","Default: 3","Range: 0 – 1024","Scope: this client","Effect: Live after Apply"};
            for(int i=0;i<lines.length&&i*13+18<description.height();i++)text(lines[i],description.x()+8,description.y()+8+i*13,i==0?0xdfad70:0xe5e3df);
        }
        text("1 unsaved",60,layout.footer()-10,0xa8a5a1);
        button("Info",16,layout.footer(),36,24);
        button("Undo",width-214,layout.footer(),62,24);
        button("Apply",width-146,layout.footer(),62,24);
        button("Done",width-78,layout.footer(),62,24);
        text("Java2D layout preview • in-game typography differs",16,height-12,0xa8a5a1);
        graphics.dispose();ImageIO.write(image,"png",output.toFile());
    }
    public static void main(String[] args)throws Exception{
        Path output=Path.of(args[0]);Files.createDirectories(output);
        render(640,360,output.resolve("settings-preview-wide.png"));
        render(320,240,output.resolve("settings-preview-compact.png"));
    }
}
