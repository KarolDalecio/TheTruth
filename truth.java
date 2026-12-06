import ascii.assets.AsciiAssets;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;


public class truth extends JPanel {
    static final int COLS=192, ROWS=151, CW=6, CH=10, W=COLS*CW, H=ROWS*CH;
    static final int FPS=60;
    static final double DURATION=14;

    static final double SWAY=6.0;
    static final double SPEED=1.0;
    static final String RAMP=" .,:;+=*#%@";

    final int[] body   = AsciiAssets.load(AsciiAssets.Layer.BODY, COLS, ROWS);
    final int[] closed = AsciiAssets.load(AsciiAssets.Layer.CLOSED, COLS, ROWS);
    final int[] shadow = AsciiAssets.load(AsciiAssets.Layer.SHADOW, COLS, ROWS);
    final int[] eye    = AsciiAssets.load(AsciiAssets.Layer.EYE, COLS, ROWS);
    final int[] when   = AsciiAssets.load(AsciiAssets.Layer.TIME, COLS, ROWS);

    final float[] grown=new float[ROWS*COLS];
    final float[] tx=new float[ROWS*COLS], ty=new float[ROWS*COLS];
    final float[] rx=new float[ROWS*COLS], ry=new float[ROWS*COLS];
    final float[] phase1=new float[ROWS*COLS], phase2=new float[ROWS*COLS];
    final int[][] tiles=new int[64][CW*CH];
    final BufferedImage frame=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
    final int[] pixels=((DataBufferInt)frame.getRaster().getDataBuffer()).getData();
    long start=System.nanoTime(), pausedAt=0; boolean paused=false;
    static double clamp(double a){return Math.max(0,Math.min(1,a));}
    static double smooth(double a){a=clamp(a); return a*a*(3-2*a);}
    truth(){
        prepareFlow();
        setBackground(Color.BLACK); setPreferredSize(new Dimension(760,996));
        for(int i=1;i<64;i++){
            BufferedImage cell=new BufferedImage(CW,CH,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=cell.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(new Font(Font.MONOSPACED,Font.PLAIN,10));
            double q=i/63.0; int ink=(int)(100+155*Math.pow(q,.62));
            int ch=Math.max(1,(int)Math.round(q*(RAMP.length()-1)));
            g.setColor(new Color(ink,ink,ink)); g.drawString(RAMP.substring(ch,ch+1),0,8);g.dispose();
            cell.getRGB(0,0,CW,CH,tiles[i],0,CW);
        }
    }
    void prepareFlow(){

        float[] d=new float[ROWS*COLS];
        for(int k=0;k<d.length;k++) d[k]=(closed[k]>13 || body[k]>20 || eye[k]>0)?0:1000;
        for(int y=0;y<ROWS;y++) for(int x=0;x<COLS;x++){
            int k=y*COLS+x;
            if(x>0)d[k]=Math.min(d[k],d[k-1]+1);
            if(y>0)d[k]=Math.min(d[k],d[k-COLS]+1.67f);
            if(x>0&&y>0)d[k]=Math.min(d[k],d[k-COLS-1]+1.95f);
            if(x<COLS-1&&y>0)d[k]=Math.min(d[k],d[k-COLS+1]+1.95f);
        }
        for(int y=ROWS-1;y>=0;y--) for(int x=COLS-1;x>=0;x--){
            int k=y*COLS+x;
            if(x<COLS-1)d[k]=Math.min(d[k],d[k+1]+1);
            if(y<ROWS-1)d[k]=Math.min(d[k],d[k+COLS]+1.67f);
            if(x<COLS-1&&y<ROWS-1)d[k]=Math.min(d[k],d[k+COLS+1]+1.95f);
            if(x>0&&y<ROWS-1)d[k]=Math.min(d[k],d[k+COLS-1]+1.95f);
        }
        for(int y=0;y<ROWS;y++) for(int x=0;x<COLS;x++){
            int k=y*COLS+x;
            double dx=x-96,dy=(y-77)*CH/(double)CW;
            double radius=Math.hypot(dx,dy),a=Math.atan2(dy,dx);
            double amp=SWAY*smooth((d[k]-2)/27.0);

            phase1[k]=(float)(5*a-.065*radius+0.8*Math.sin(3*a));
            phase2[k]=(float)(-3*a-.095*radius);
            tx[k]=(float)(-Math.sin(a)*amp);ty[k]=(float)(Math.cos(a)*amp*CW/CH);
            rx[k]=(float)(Math.cos(a)*amp);ry[k]=(float)(Math.sin(a)*amp*CW/CH);
        }
    }
    double sample(double x,double y){
        if(x<0||y<0||x>COLS-1||y>ROWS-1)return 0;
        int ix=(int)x,iy=(int)y,j=iy*COLS+ix;
        int jx=Math.min(ix+1,COLS-1)-ix,jy=(Math.min(iy+1,ROWS-1)-iy)*COLS;
        double fx=x-ix,fy=y-iy;
        return (grown[j]*(1-fx)+grown[j+jx]*fx)*(1-fy)
            +(grown[j+jy]*(1-fx)+grown[j+jy+jx]*fx)*fy;
    }
    void render(double t){

        for(int k=0;k<grown.length;k++)
            grown[k]=(float)(shadow[k]*smooth((t-when[k]*10.0/63.0+.35)/.8));
        double clock=t*SPEED;
        double fade=smooth(t/2.0);
        double opening=smooth((t-2.0)/5.2);
        double slit=smooth((t-1.2)/.8);
        for(int y=0;y<ROWS;y++) for(int x=0;x<COLS;x++){
            int k=y*COLS+x;
            double sx=(x+.5)*385.0/COLS, sy=(y+.5)*504.0/ROWS;
            double wave=.78*Math.sin(clock*1.65+phase1[k])+.22*Math.sin(clock*2.35+phase2[k]);
            double curl=.30*Math.sin(clock*1.14+phase2[k]);
            int back=(int)Math.round(sample(x-fade*(tx[k]*wave+rx[k]*curl),
                                            y-fade*(ty[k]*wave+ry[k]*curl)));
            int front=closed[k];
            if(eye[k]>0){
                
                double center=190.5+(sy-258)*.012;
                double half=31*Math.max(0,1-Math.abs(sy-258)/60.0);
                double aperture=(opening*half)+slit*.65;
                double reveal=smooth((aperture-Math.abs(sx-center)+1.0)/1.8)*slit;
                if(opening>=.999) reveal=1;
                front=(int)Math.round(closed[k]+(body[k]-closed[k])*reveal);
                if(opening<.08 && slit>0 && Math.abs(sy-258)<55 && Math.abs(sx-center)<1.3)
                    front=(int)(front*(1-slit*(1-opening/.08)));
            }
            int level=Math.max(back,front);
            int[] tile=tiles[Math.max(0,Math.min(63,level))];
            int offset=y*CH*W+x*CW;
            for(int r=0;r<CH;r++) System.arraycopy(tile,r*CW,pixels,offset+r*W,CW);
        }
    }
    double time(){return ((paused?pausedAt:System.nanoTime())-start)/1e9;}
    @Override protected void paintComponent(Graphics g0){super.paintComponent(g0); Graphics2D g=(Graphics2D)g0; double scale=Math.min(getWidth()/(double)W,getHeight()/(double)H);int w=(int)(W*scale),h=(int)(H*scale);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(frame,(getWidth()-w)/2,(getHeight()-h)/2,w,h,null);}
    public static void main(String[] args) throws Exception {
        truth a=new truth();
        if(args.length>0 && args[0].equals("--frame")){a.render(Double.parseDouble(args[1]));ImageIO.write(a.frame,"png",new File(args[2]));return;}
        if(args.length>0 && args[0].equals("--video")){
            int fps=60; BufferedImage out=new BufferedImage(768,1006,BufferedImage.TYPE_3BYTE_BGR);byte[] b=((DataBufferByte)out.getRaster().getDataBuffer()).getData();
            BufferedOutputStream os=new BufferedOutputStream(System.out,1<<20);
            for(int i=0;i<fps*DURATION;i++){a.render(i/(double)fps);Graphics2D g=out.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(a.frame,0,0,768,1006,null);g.dispose();os.write(b);}os.flush();return;
        }
        SwingUtilities.invokeLater(()->{
            JFrame f=new JFrame("ASCII Horror — R: reiniciar | Espaço: pausar | F: tela cheia"); f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); f.add(a);f.pack();f.setLocationRelativeTo(null);
            f.addKeyListener(new KeyAdapter(){public void keyPressed(KeyEvent e){switch(e.getKeyCode()){
                case KeyEvent.VK_R: a.start=System.nanoTime();a.paused=false;break;
                case KeyEvent.VK_SPACE: if(a.paused){a.start+=System.nanoTime()-a.pausedAt;a.paused=false;}else{a.pausedAt=System.nanoTime();a.paused=true;}break;
                case KeyEvent.VK_F: GraphicsDevice d=GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();d.setFullScreenWindow(d.getFullScreenWindow()==null?f:null);break;
                case KeyEvent.VK_ESCAPE: System.exit(0);break;
            }}});
            f.setVisible(true);new Timer(1000/FPS,e->{a.render(a.time());a.repaint();}).start();
        });
    }
}
