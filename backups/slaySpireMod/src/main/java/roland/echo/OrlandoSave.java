package roland.echo;

import basemod.abstracts.CustomSavable;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;

public class OrlandoSave implements CustomSavable<Boolean> {
    @SpirePatch(clz = AbstractPlayer.class, method = SpirePatch.CLASS)
    public static class Run {
        public static final SpireField<Boolean> used = new SpireField<>(() -> false);
    }
    @Override public Boolean onSave() {
        return AbstractDungeon.player != null && Run.used.get(AbstractDungeon.player);
    }
    @Override public void onLoad(Boolean used) {
        if (AbstractDungeon.player != null) Run.used.set(AbstractDungeon.player, Boolean.TRUE.equals(used));
    }
}
