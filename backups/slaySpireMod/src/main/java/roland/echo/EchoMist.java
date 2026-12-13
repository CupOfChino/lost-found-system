package roland.echo;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

/** 里恩的准备墨焰。所有残像和罗兰共用一张动态纹理，上半为背烟，下半为脚前墨焰。 */
public final class EchoMist {
    private EchoMist() {}

    // 原片 124 帧，前 15 帧已做首尾交叠。后面的冲步不属于循环。
    private static final int LOOP=109, WIDTH=360, HEIGHT=216;
    private static final String PATH="/img/effects_Roland/Furioso/ready-mask.frames";
    private static final byte[][] frames=new byte[LOOP][];
    private static DataInputStream source;
    private static Texture texture;
    private static int loaded, shown=-1;
    private static long lastTick=-1;
    private static float phase;
    private static boolean failed;

    private static void closeStream() {
        if (source!=null) {
            try { source.close(); } catch (IOException ignored) {}
            source=null;
        }
    }

    static void clear() {
        closeStream();
        if (texture!=null) texture.dispose();
        texture=null;
        java.util.Arrays.fill(frames,null);
        loaded=0;
        shown=-1;
        lastTick=-1;
        phase=0;
        failed=false;
    }

    // 只按需读取压缩帧。即使掉帧，跳过的帧也无需解码或上传。
    private static void upload(int index) throws IOException {
        if (loaded==0) {
            InputStream stream=EchoMist.class.getResourceAsStream(PATH);
            if (stream==null) throw new IOException(PATH);
            source=new DataInputStream(new BufferedInputStream(stream));
        }
        while (loaded<=index) {
            int size=Integer.reverseBytes(source.readInt());
            if (size<=0 || size>1024*1024) throw new IOException("Invalid ink frame "+loaded);
            byte[] png=new byte[size];
            source.readFully(png);
            frames[loaded++]=png;
        }
        if (loaded==LOOP) closeStream();
        byte[] png=frames[index];
        Pixmap image=new Pixmap(png,0,png.length);
        try {
            if (image.getWidth()!=WIDTH || image.getHeight()!=HEIGHT*2)
                throw new IOException("Invalid ink dimensions");
            if (texture==null) {
                texture=new Texture(image);
                texture.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
            } else texture.draw(image,0,0);
            shown=index;
        } finally { image.dispose(); }
    }

    private static boolean ready() {
        if (failed) return false;
        long tick=Gdx.graphics.getFrameId();
        if (texture!=null && tick==lastTick) return true;
        if (texture!=null) phase=(phase+30f*Math.min(.1f,Gdx.graphics.getDeltaTime()))%LOOP;
        lastTick=tick;
        if ((int)phase!=shown) {
            try { upload((int)phase); }
            catch (IOException | RuntimeException e) {
                closeStream();
                failed=true;
                Gdx.app.error("Roland","Cannot load Furioso ink",e);
                return false;
            }
        }
        return true;
    }

    // 原片脚点 (426,369)，画布 800×480，朝左。先画背层，再画人物和前层。
    public static boolean draw(SpriteBatch b,float x,float y,float w,float h,
                               boolean flip,boolean front,float tint,float opacity) {
        if (opacity<=0 || w<=0 || h<=0) return true;
        if (!ready()) return false;
        float old=b.getPackedColor();
        float anchor=flip ? 1-426f/800f : 426f/800f;
        // 编辑器允许罗兰的烟雾浓度调至 2。超出 1 的部分用同帧叠绘。
        for (float strength=opacity;strength>0;strength-=1f) {
            b.setColor(tint,tint,tint,Math.min(1f,strength));
            b.draw(texture,x-anchor*w,y-(1-369f/480f)*h,0,0,w,h,1,1,0,
                    0,front?HEIGHT:0,WIDTH,HEIGHT,flip,false);
        }
        b.setColor(old);
        return true;
    }
}
