package actions;

import basemod.abstracts.AbstractCardModifier;
import basemod.cardmods.EtherealMod;
import basemod.cardmods.ExhaustMod;
import basemod.cardmods.RetainMod;
import basemod.helpers.CardModifierManager;
import cards.NotLies_Roland;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.random.Random;
import java.util.ArrayList;

public class RandomCardCostAction extends AbstractGameAction {
    // Do not set flags before BaseMod checks shouldApply. Only remove modifiers owned by Pinocchio.
    public static class Exhaust extends ExhaustMod {
        @Override public String identifier(AbstractCard c) { return "roland:LieExhaust"; }
        @Override public AbstractCardModifier makeCopy() { return new Exhaust(); }
    }
    public static class Ethereal extends EtherealMod {
        @Override public String identifier(AbstractCard c) { return "roland:LieEthereal"; }
        @Override public AbstractCardModifier makeCopy() { return new Ethereal(); }
    }
    public static class Retain extends RetainMod {
        @Override public String identifier(AbstractCard c) { return "roland:LieRetain"; }
        @Override public AbstractCardModifier makeCopy() { return new Retain(); }
    }
    public static void toggle(AbstractCard c, int n) {
        AbstractCardModifier mod=n==0 ? new Exhaust() : n==1 ? new Ethereal() : new Retain();
        String id=mod.identifier(c);
        if (CardModifierManager.hasModifier(c,id))
            CardModifierManager.removeModifiersById(c,id,false);
        else CardModifierManager.addModifier(c,mod);
        c.initializeDescription();
    }
    @Override public void update() {
        isDone=true;
        Random rng=AbstractDungeon.cardRandomRng;
        ArrayList<AbstractCard> hand=AbstractDungeon.player.hand.group;
        for (int i=0;i<hand.size();i++) {
            AbstractCard c=hand.get(i);
            if (NotLies_Roland.ID.equals(c.cardID)) continue;
            if (rng.randomBoolean()) {
                if (!c.upgraded) c.upgrade();
                else {
                    AbstractCard base=c.makeCopy();
                    if (base!=null && !base.upgraded) {
                        base.uuid=c.uuid;
                        base.misc=c.misc;
                        base.current_x=c.current_x;
                        base.current_y=c.current_y;
                        base.drawScale=c.drawScale;
                        base.freeToPlayOnce=c.freeToPlayOnce;
                        base.retain=c.retain;
                        CardModifierManager.copyModifiers(c,base,false,false,false);
                        hand.set(i,base);
                        c=base;
                    }
                }
                c.initializeDescription();
            }
            if (c.cost>=0 && c.costForTurn>=0) {
                int cost=rng.random(3);
                c.isCostModified |= c.cost!=cost;
                c.cost=cost;
                c.costForTurn=cost;
                c.isCostModifiedForTurn=false;
            }
            if (rng.random(3)==0) toggle(c,rng.random(2));
        }
        AbstractDungeon.player.hand.refreshHandLayout();
        AbstractDungeon.player.hand.applyPowers();
    }
}
