package vfx;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import static vfx.SlashInk.*;

/** Furioso 专用命中层。瞬移只留短墨痕，刀光围绕目标自己的高度展开。 */
final class FuriosoCuts {
    private static Texture shotInk;
    private SpriteBatch b;
    private float x,y,s,face,floor;

    void begin(SpriteBatch batch,AbstractMonster m,float scale,float direction) {
        b=batch;x=m.hb.cX;y=m.hb.cY;floor=m.hb.y;
        s=scale;face=direction;
    }

    void blink(float ax,float ay,float bx,float by,float age) {
        float a=1-ease(age/.085f);
        for(int i=0;i<5;i++){
            float h=s*(49+i*27),dy=(i%2==0?12:-11)*s;
            float u=i*.046f+.26f*(1-a);
            float start=MathUtils.lerp(ax,bx,u),end=MathUtils.lerp(bx,ax,.04f*i);
            stroke(b,start,ay+h+dy,end,by+h,s*(13-i*2),BLACK,a*.81f);
            stroke(b,start,ay+h+dy+4*s,end,by+h+2*s,s*(i==2?2.1f:.9f),ICE,a*.81f);
        }
    }

    void accent(int beat,float age) {
        if (age<-.045f || age>.205f || (beat!=11 && beat!=17 && beat!=5)) return;
        float a=ease((age+.045f)/.048f)*(1-ease(age/.205f));
        glow(b,x,y,s*(beat==17?1380:960),s*890,0,BLACK,a*.95f);
        if (beat==17) glow(b,x,y,s*740,s*590,0,BLACK,a*.87f);
    }

    void shot(int index,float age) {
        if (age>=.145f) return;
        float power=index==2?1.2f:1, a=1-ease(age/.137f);
        float tx=x+s*face*(index-1)*26,ty=y+s*(index==0?19:index==1?-21:1);
        float spread=out(age/.052f);
        if(shotInk==null) shotInk=ImageMaster.loadImage("img/effects_Roland/LuoJi_attack.png");
        float k=(.17f+.39f*spread)*s*power;
        // 射击原图的破口在 (348,205)，对齐破口才能让银芯落在墨迹中央。
        b.setColor(1,1,1,.91f*a);
        b.draw(shotInk,tx-348*k,ty-(shotInk.getHeight()-205)*k,348*k,(shotInk.getHeight()-205)*k,
                shotInk.getWidth()*k,shotInk.getHeight()*k,face,1,face*(index-1)*21,
                0,0,shotInk.getWidth(),shotInk.getHeight(),false,false);
        flash(b,tx,ty,s*power*(47+56*spread),face*(index-1)*25,a,STEEL);
        flecks(b,tx,ty,s*.8f,age/.14f,20*index,index,10,ICE);
    }

    void hit(int index,int pose,float angle,float curve,float age) {
        boolean last=index==17, ground=pose==6, thrust=pose==2 || pose==3;
        float life=last?.36f:ground?.266f:thrust?.129f:.181f;
        if(age>=life || pose==4) return;
        float t=age/life, a=1-ease((t-.14f)/.86f), power=last?1.48f:ground?1.2f:thrust?.84f:1;
        float cx=x,cy=ground?floor+s*15:y;
        if(thrust)cy+=(pose==2?-11:10)*s;
        if(face<0){angle=180-angle;curve=-curve;}
        if(ground) {
            float h=out(t*2.8f);
            for(int i=-1;i<=1;i+=2){
                float edge=cx+i*s*(24+247*h);
                stroke(b,cx,cy,edge,cy+4*s,17*s*a,BLACK,a);
                stroke(b,cx,cy+4*s,edge,cy+6*s,6*s*a,WHITE,a);
                for(int j=0;j<5;j++){
                    float dust=out(unit(t*1.7f)),dir=i*(34+j*36)*s;
                    stroke(b,cx+dir*dust*.69f,cy,cx+dir*dust,cy+s*(108-18*j)*dust,13*s*a,BLACK,a);
                }
            }
        } else {
            arc(cx,cy,s*power,angle,s*curve,t,a,thrust);
            if (last) {
                // 最后一击让耀斑沿斩线展开，墨迹慢半拍才落尽。
                float q=out(t*2.6f);
                float dx=185*s*q*MathUtils.cosDeg(angle),dy=185*s*q*MathUtils.sinDeg(angle);
                glow(b,x,y,790*s,220*s,angle,ICE,.69f*(1-ease(t*2)));
                stroke(b,x-dx,y-dy,x+dx,y+dy,18*s*a,WHITE,a*.86f);
            }
            if(pose==7) arc(cx,cy-24*s,s*.84f,angle+face*19,-curve*s*.66f,t,a,false);
            if(last) {
                float q=unit(t*1.5f);
                stroke(b,x-200*s,y,x+200*s,y,3*s,ICE,1-q);
                glow(b,x,y,790*s,104*s,0,STEEL,1-q);
            }
        }
        flash(b,cx,cy,s*power*(63+72*out(t*3)),angle,1-ease(t*1.82f),ICE);
        flecks(b,cx,cy,s*power,t,ground?29:angle,index,last?26:ground?19:11,ICE);
    }

    private void arc(float x,float y,float size,float angle,float bend,float t,float a,boolean straight) {
        float head=.53f+.47f*out(t*4.2f),tail=.79f*ease((t-.18f)/.88f);
        float len=(straight?482:432)*size;
        float thick=(straight?18:33)*size*(1-.59f*t);
        float sn=MathUtils.sinDeg(angle),cs=MathUtils.cosDeg(angle);
        // 墨带、冷色反光和白刃有不同的收笔速度，边缘的两根飞白错开起止点。
        sweep(b,x,y,len,angle,bend,thick*1.55f,tail*.78f,head,BLACK,a*.95f);
        sweep(b,x+sn*thick*.48f,y-cs*thick*.48f,len*.94f,angle,bend*.98f,thick*.23f,tail,head,BLACK,a);
        sweep(b,x,y,len,angle,bend,thick*.68f,tail,head,STEEL,a*.85f);
        sweep(b,x,y,len,angle,bend,thick*.32f,tail,head,WHITE,a);
        float delta=thick*.73f;
        sweep(b,x-sn*delta,y+cs*delta,len*1.045f,angle,bend*.9f,thick*.065f,.11f+tail*.82f,head,ICE,a);
        sweep(b,x+sn*delta,y-cs*delta,len*.89f,angle,bend*1.12f,thick*.085f,tail,head*.92f,ICE,a*.76f);
        float u=head*2-1;
        glow(b,x+cs*len*.5f*u-sn*bend*u*u,y+sn*len*.5f*u+cs*bend*u*u,
                120*size,37*size,angle,ICE,1-ease(t*3));
    }
}
