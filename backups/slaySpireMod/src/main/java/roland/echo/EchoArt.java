package roland.echo;

import java.util.EnumMap;
import static roland.echo.Kind.*;
import static roland.echo.Echoes.*;

/** Each source drawing faces left. Keep the body's pivot independent of the blade and trails. */
final class EchoArt {
    // Roland.png and Roland_mask.png both stand about 310 px from crown to sole.
    static final float HEIGHT=310f;
    final String path;
    final int footX, footY;
    final float scale;

    private EchoArt(String file, int x, int y, int height) {
        path="img/echo/sd/"+file+".png";
        footX=x;
        footY=y;
        scale=HEIGHT/height;
    }

    private static final class Set {
        final EchoArt ready, move, guard, attack;
        final String prefix;
        final int height;

        // Height from head to sole in the default pose. Coordinates start at the top left.
        Set(String name, int h, int x, int y, int mx, int my, int gx, int gy, String action, int ax, int ay) {
            prefix=name+"_";
            height=h;
            ready=pose("Default",x,y);
            move=pose("Move",mx,my);
            guard=pose("Guard",gx,gy);
            attack=pose(action,ax,ay);
        }
        EchoArt pose(String name,int x,int y) { return new EchoArt(prefix+name,x,y,height); }
    }

    private static final EnumMap<Kind,Set> art=new EnumMap<>(Kind.class);
    private static final Set[] forms={
        new Set("purple_tear_j/ThePurpleTearJ",438, 166,438, 310,416, 186,480, "Slash",619,743),
        new Set("purple_tear_z/ThePurpleTearZ",489, 387,489, 475,484, 358,489, "Penetrate",784,438),
        new Set("purple_tear_h/ThePurpleTearH",480, 145,480, 305,410, 169,480, "Hit",850,432),
        new Set("purple_tear_g/ThePurpleTearG",480, 150,480, 298,410, 169,480, "Slash",525,816)
    };
    static {
        art.put(FINN,   new Set("finn/Finn",478, 304,478, 162,443, 137,426, "Slash",150,420));
        art.put(ZWEI,   new Set("zwei_unit1/ZweiUnit1",480, 343,480, 142,445, 126,469, "Penetrate",494,450));
        art.put(DAWN,   new Set("salvador/Salvador",484, 111,484, 181,471, 246,468, "Slash",285,465));
        art.put(SHI,    new Set("yujin/Yujin",432, 158,441, 221,436, 357,442, "Slash",272,429));
        art.put(OLIVIER,new Set("olivier/Olivier",479, 434,479, 479,477, 230,484, "Hit",677,498));
        art.put(LIU,    new Set("liu_unit1/Liu1Unit",473, 120,473, 134,443, 185,386, "Slash",415,594));
        art.put(BLUE,   new Set("argalia/Argalia",524, 238,524, 375,431, 303,519, "Hit",537,479));
        art.put(WHITE,  new Set("angelica/Angelica",493, 362,501, 265,418, 318,466, "Hit",456,500));
        art.put(ORLANDO,new Set("roland3/BlackSilence3",532, 166,593, 312,417, 315,560, "DurandalDown_S1",162,500));
    }
    private static final EchoArt finnReady=art.get(FINN).pose("Hit",145,435);
    private static final EchoArt shiReady=art.get(SHI).pose("Hit",214,466);
    private static final EchoArt shiRaise=art.get(SHI).pose("S2",119,441);
    private static final EchoArt shiFlash=art.get(SHI).pose("S1",119,441);
    private static final EchoArt raised=art.get(ORLANDO).pose("DurandalUp_Slash",162,866);
    private static final EchoArt cut=art.get(WHITE).pose("Slash",281,567);
    private static final EchoArt shot=art.get(WHITE).pose("Fire",546,489);
    private static final EchoArt thrust=art.get(WHITE).pose("Penetrate",1120,418);
    private static final EchoArt heavy=art.get(WHITE).pose("S1",797,509);

    static EchoArt frame(Unit u,float t) {
        Set set=u.kind==VIOLET?forms[u.stance]:art.get(u.kind);
        switch(u.motion) {
            case GUARD: return set.guard;
            case REPRISE:
                if (u.kind==SHI) return t>=.30f && t<.65f ? shiFlash : shiRaise;
                return set.ready;
            case ARRIVE: return t<.54f?set.move:set.ready;
            case ATTACK:
                if (t<.22f) {
                    if (u.kind==FINN) return finnReady;
                    if (u.kind==SHI) return shiReady;
                    if (u.kind==ORLANDO) return raised;
                    return set.move;
                }
                if (u.kind==WHITE && u.pageId!=null) {
                    switch(u.pageId) {
                        case "LuoJi_Roland": return shot;
                        case "ALS_Roland": case "KaLiSiTa_Roland": return thrust;
                        case "LunPan_Roland": return heavy;
                        case "BeechTrees_Roland": case "Mo_Roland": case "Durandal_Roland": return cut;
                        default: break;
                    }
                }
                return set.attack;
            default: return set.ready;
        }
    }
}
