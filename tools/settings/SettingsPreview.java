import io.github.dirtyredz.evileyeclient.screens.settings.layout.SettingsLayout;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Headless geometry review, not a Minecraft rendering or blur test. */
public final class SettingsPreview {
    static Graphics2D g;
    static void panel(int x,int y,int w,int h,int color){g.setColor(new Color(color));g.fillRect(x,y,w,h);}
    static void text(String s,int x,int y,int color){g.setColor(new Color(color));g.drawString(s,x,y+9);}
    static void button(String s,int x,int y,int w){panel(x,y,w,20,0x263532);text(s,x+6,y+4,0xe5eeed);}
    static void render(int width,int height,Path file)throws Exception{
        var image=new BufferedImage(width*2,height*2,BufferedImage.TYPE_INT_RGB);
        g=image.createGraphics();g.scale(2,2);g.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,10));
        var l=SettingsLayout.of(width,height);panel(0,0,width,height,0x171e22);
        panel(8,10,width-44,20,0x0c1114);text("Search all settings...",14,14,0xa8b5b3);button("X",width-30,10,22);
        var side=l.rail();panel(side.x(),side.y(),side.width(),side.height(),0x101719);
        var logo=ImageIO.read(Path.of("src/main/resources/assets/evileye_client/textures/gui/logo.png").toFile());
        g.drawImage(logo,side.x()+8,side.y()+8,null);text("Evil Eye Client",side.x()+30,side.y()+6,0xb1eee1);
        text("0.9.0",side.x()+30,side.y()+20,0xa8b5b3);
        String[] sections={"Sorting","Placement","Action rail","FPS","Effects","Health","Pickup","Equipment"};
        for(int i=0;i<sections.length;i++){
            int y=side.y()+36+i*20;if(y+20>side.y()+side.height())break;
            if(i==3){panel(side.x(),y,side.width(),20,0x304442);panel(side.x()+side.width()-3,y,3,20,0xb1eee1);}
            text(sections[i],side.x()+8,y+6,0xb1eee1);
        }
        var header=l.tabs();panel(header.x(),header.y(),header.width(),header.height(),0x101516);
        g.drawImage(logo,header.x()+5,header.y()+5,null);text("Evil Eye Client",header.x()+27,header.y()+9,0xb1eee1);
        var list=l.list();panel(list.x(),list.y(),list.width(),list.height(),0x182024);
        text("<> FPS",list.x()+8,list.y()+8,0xb1eee1);
        String[] names={"Show FPS","Screen corner","Horizontal inset","Vertical inset","Minimum FPS","Average FPS"};
        String[] values={"[x]","TOP_LEFT","8 px","8 px","[ ]","[ ]"};
        for(int i=0;i<names.length;i++){
            int y=list.y()+32+i*l.rowHeight(false);if(y+l.rowHeight(false)>list.y()+list.height())break;
            var row=l.row(y,false);text(names[i],row.label().x(),y,0xe5eeed);
            button(values[i],row.control().x(),row.control().y(),row.control().width());
        }
        var d=l.description();if(d.height()>0){
            panel(d.x(),d.y(),d.width(),d.height(),0x182024);
            String[] lines={"Screen corner","fps.corner","","Screen corner for the FPS","counter.","","Default: TOP_LEFT","Scope: This client","Effect: Live after Apply"};
            for(int i=0;i<lines.length;i++)text(lines[i],d.x()+8,d.y()+8+i*12,0xe5eeed);
        }
        text("1 unsaved",60,l.footer()-10,0xa8b5b3);button("Undo",width-214,l.footer(),62);
        button("Apply",width-146,l.footer(),62);button("Done",width-78,l.footer(),62);
        text("Layout preview only; in-game acceptance required",8,height-12,0xa8b5b3);
        g.dispose();ImageIO.write(image,"png",file.toFile());
    }
    public static void main(String[] args)throws Exception{
        Path out=Path.of(args[0]);Files.createDirectories(out);
        render(640,360,out.resolve("settings-640.png"));render(1280,720,out.resolve("settings-1280.png"));
        render(320,240,out.resolve("settings-320.png"));
    }
}
