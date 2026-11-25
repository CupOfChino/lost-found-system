package cards;

import actions.DarkSlientGloves_RolandAction;
import basemod.BaseMod;
import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import roland.patches.AbstractCardEnum;

public class DarkSlientGloves_Roland extends CustomCard {

    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings("DarkSlientGloves_Roland");
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String UPGRADE_DESCRIPTION = cardStrings.UPGRADE_DESCRIPTION;

    public static final String ID = "DarkSlientGloves_Roland";
    public static final String IMG_PATH = "img/cards_Roland/DarkSlientGloves_Roland.png";

    public DarkSlientGloves_Roland() {
        super(ID, NAME, IMG_PATH, 1, DESCRIPTION, CardType.SKILL,
                AbstractCardEnum.Roland_COLOR, CardRarity.UNCOMMON, CardTarget.NONE);
        this.exhaust = true;
        this.isEthereal = true;
        this.cardsToPreview = (AbstractCard) new Furious_Roland();
    }

    public static final String[] DARK_SILENT_PAGES = {
            "Durandal_Roland",
            "OldMan_Roland",
            "Mo_Roland",
            "LangYa_Roland",
            "ALS_Roland",
            "BeechTrees_Roland",
            "LuoJi_Roland",
            "KaLiSiTa_Roland",
            "LunPan_Roland"
    };

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        if (AbstractDungeon.isScreenUp || AbstractDungeon.player.hand.size() >= BaseMod.MAX_HAND_SIZE) {
            return;
        }

        AbstractDungeon.actionManager.addToBottom(new DarkSlientGloves_RolandAction());
    }

    @Override
    public AbstractCard makeCopy() {
        return new DarkSlientGloves_Roland();
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeBaseCost(0);
            this.rawDescription = UPGRADE_DESCRIPTION;
            this.isEthereal = false;
            initializeDescription();
        }
    }
}