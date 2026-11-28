package vfx;

import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;

public class Usually_AttackEffect extends FadingSpriteEffect {
    public Usually_AttackEffect(AbstractCreature target, String texturePath) {
        super(target, texturePath);
        CardCrawlGame.sound.play("ATTACK_HEAVY", 1.0f);
    }
}
