package patches;

import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.common.ShowMoveNameAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.EnemyMoveInfo;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.FieldAccess;
import javassist.expr.MethodCall;
import javassist.expr.NewExpr;

/** 用眩晕遮住本次意图，怪物的招式、段数和出招历史仍由原 AI 持有。 */
public final class WheelInterrupt {
    @SpirePatch(clz = AbstractMonster.class, method = SpirePatch.CLASS)
    public static class State {
        public static final SpireField<EnemyMoveInfo> stun = new SpireField<>(() -> null);
    }

    public static int attackDamage(AbstractMonster m) {
        switch (m.intent) {
            case ATTACK:
            case ATTACK_BUFF:
            case ATTACK_DEBUFF:
            case ATTACK_DEFEND:
                return m.getIntentDmg();
            default:
                return -1;
        }
    }

    public static void interrupt(AbstractMonster m) {
        if (m.isDeadOrEscaped() || m.halfDead || attackDamage(m) < 0 || State.stun.get(m) != null) return;
        State.stun.set(m, new EnemyMoveInfo(m.nextMove, AbstractMonster.Intent.STUN, -1, 0, false));
        m.createIntent();
    }

    public static EnemyMoveInfo displayedMove(AbstractMonster m, EnemyMoveInfo planned) {
        EnemyMoveInfo stun = State.stun.get(m);
        if (stun == null) return planned;
        // 转阶段时沿用怪物自己选定的下一招，渲染不能写坏它的 nextMove。
        stun.nextMove = planned.nextMove;
        return stun;
    }

    public static ShowMoveNameAction moveNameAction(AbstractMonster m) {
        // 单参数原版构造器会清掉招式名，保留到原招真正执行时再显示。
        return State.stun.get(m) == null ? new ShowMoveNameAction(m) : new ShowMoveNameAction(m, null);
    }

    public static boolean skipTurn(final AbstractMonster m) {
        if (State.stun.get(m) == null) return false;
        if (m.halfDead || m.isDeadOrEscaped()) {
            State.stun.set(m, null);
            return false;
        }
        // 等原版的意图闪烁动作结束后再显示恢复的攻击。
        AbstractDungeon.actionManager.addToBottom(new AbstractGameAction() {
            @Override public void update() {
                State.stun.set(m, null);
                if (!m.isDeadOrEscaped() && !m.halfDead) m.createIntent();
                isDone = true;
            }
        });
        return true;
    }

    @SpirePatch(clz = AbstractMonster.class, method = "createIntent")
    public static class IntentDisplay {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override public void edit(FieldAccess f) throws CannotCompileException {
                    if (f.isReader() && f.getClassName().equals(AbstractMonster.class.getName())
                            && f.getFieldName().equals("move"))
                        f.replace("{ $_ = patches.WheelInterrupt.displayedMove($0, $proceed()); }");
                }
            };
        }
    }

    @SpirePatch(clz = GameActionManager.class, method = "getNextAction")
    public static class MonsterTurn {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override public void edit(MethodCall c) throws CannotCompileException {
                    if (c.getClassName().equals(AbstractMonster.class.getName()) && c.getMethodName().equals("takeTurn"))
                        c.replace("{ if (!patches.WheelInterrupt.skipTurn($0)) $proceed($$); }");
                }
                @Override public void edit(NewExpr e) throws CannotCompileException {
                    if (e.getClassName().equals(ShowMoveNameAction.class.getName())
                            && e.getSignature().equals("(Lcom/megacrit/cardcrawl/monsters/AbstractMonster;)V"))
                        e.replace("{ $_ = patches.WheelInterrupt.moveNameAction($1); }");
                }
            };
        }
    }

    private WheelInterrupt() {}
}
