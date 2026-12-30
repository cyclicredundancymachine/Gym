import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.regex.*;
import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

class RenderGymIcon {
    static String ns = "http://schemas.android.com/apk/res/android";
    static String attr(Element e, String k) { return e.getAttributeNS(ns, k); }
    static Color color(String s) {
        long n = Long.parseLong(s.substring(1),16);
        return new Color((int)(s.length()==9 ? n : n|0xff000000L),true);
    }
    static Paint paint(Element e, String fallback) {
        NodeList list = e.getElementsByTagName("gradient");
        if(list.getLength()==0) return color(fallback);
        Element g=(Element)list.item(0);
        return new GradientPaint(Float.parseFloat(attr(g,"startX")), Float.parseFloat(attr(g,"startY")), color(attr(g,"startColor")),
            Float.parseFloat(attr(g,"endX")), Float.parseFloat(attr(g,"endY")), color(attr(g,"endColor")));
    }
    static Document read(String file) throws Exception {
        var f=DocumentBuilderFactory.newInstance(); f.setNamespaceAware(true);
        return f.newDocumentBuilder().parse(new File(file));
    }
    public static void main(String[] args) throws Exception {
        boolean verify=args.length==1 && args[0].equals("--check");
        String root=new File(".").getCanonicalPath()+"/";
        String res=root+"android/app/src/main/res/drawable/";
        var image=new BufferedImage(512,512,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(512.0/108,512.0/108);
        Element bg=(Element)read(res+"ic_launcher_background.xml").getElementsByTagName("path").item(0);
        g.setPaint(paint(bg,"#070E1B")); g.fill(new Rectangle2D.Float(0,0,108,108));
        NodeList paths=read(res+"ic_launcher_foreground.xml").getElementsByTagName("path");
        for(int n=0;n<paths.getLength();n++) {
            Element e=(Element)paths.item(n);
            Matcher m=Pattern.compile("[MLHVz]|-?\\d+(?:\\.\\d+)?").matcher(attr(e,"pathData"));
            var tokens=new ArrayList<String>(); while(m.find()) tokens.add(m.group());
            Path2D.Float path=new Path2D.Float(); float x=0,y=0;
            for(int i=0;i<tokens.size();) {
                String cmd=tokens.get(i++);
                if(cmd.equals("z")) { path.closePath(); continue; }
                if(cmd.equals("M")||cmd.equals("L")) { x=Float.parseFloat(tokens.get(i++));y=Float.parseFloat(tokens.get(i++)); }
                if(cmd.equals("H")) x=Float.parseFloat(tokens.get(i++));
                if(cmd.equals("V")) y=Float.parseFloat(tokens.get(i++));
                if(cmd.equals("M")) path.moveTo(x,y); else path.lineTo(x,y);
            }
            String fill=attr(e,"fillColor");
            if(!fill.isEmpty()) {g.setPaint(color(fill));g.fill(path);}
            String width=attr(e,"strokeWidth");
            if(!width.isEmpty()) {
                String stroke=attr(e,"strokeColor");
                g.setPaint(paint(e,stroke.isEmpty()?"#FFFFFF":stroke));
                g.setStroke(new BasicStroke(Float.parseFloat(width),BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                g.draw(path);
            }
        }
        g.dispose();
        if(!verify) ImageIO.write(image,"png",new File(root+"artifacts/gym-icon-preview-2026-12-02.png"));
        String[] densities={"mdpi","hdpi","xhdpi","xxhdpi","xxxhdpi"};
        int[] sizes={48,72,96,144,192};
        for(int i=0;i<sizes.length;i++) {
            for(boolean round:new boolean[]{false,true}) {
                int size=sizes[i];
                var output=new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);
                Graphics2D raster=output.createGraphics();
                raster.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                raster.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                Shape mask=round?new Ellipse2D.Double(0,0,size,size):new RoundRectangle2D.Double(0,0,size,size,size*.22,size*.22);
                raster.setColor(Color.WHITE);raster.fill(mask);
                raster.setComposite(AlphaComposite.SrcIn);
                // Remove adaptive-only outer padding for the fixed package-icon canvas.
                raster.drawImage(image,0,0,size,size,66,66,446,446,null);
                raster.dispose();
                File target=new File(res+"../mipmap-"+densities[i]+"/ic_app"+(round?"_round":"")+".png");
                if(verify) {
                    BufferedImage actual=ImageIO.read(target);
                    if(actual==null || actual.getWidth()!=size || actual.getHeight()!=size ||
                        !Arrays.equals(output.getRGB(0,0,size,size,null,0,size),actual.getRGB(0,0,size,size,null,0,size)))
                        throw new IllegalStateException("Stale package icon: "+target+". Run java scripts/RenderGymIcon.java from the repository root.");
                } else ImageIO.write(output,"png",target);
            }
        }
        if(verify) {
            Document manifest=read(root+"android/app/src/main/AndroidManifest.xml");
            Element app=(Element)manifest.getElementsByTagName("application").item(0);
            Element activity=(Element)manifest.getElementsByTagName("activity").item(0);
            if(!attr(app,"icon").equals("@mipmap/ic_app") || !attr(app,"roundIcon").equals("@mipmap/ic_app_round") || !attr(activity,"icon").equals("@mipmap/ic_launcher"))
                throw new IllegalStateException("Package/round icons must retain raster resources; launcher activity must retain its adaptive resource. Review the Recents regression notes before changing this contract.");
            System.out.println("Verified 10 package icon rasters against current vector artwork and checked package/round/activity references.");
        }
    }
}
