package chupakabr.plugins.realisticdeaths.configuration;

import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import pl.mikigal.config.Config;
import pl.mikigal.config.annotation.Comment;
import pl.mikigal.config.annotation.ConfigName;

import java.util.List;

@ConfigName("config")
public interface GeneralConfig extends Config {

    @Comment("Будет ли труп получать урон в лаве(1 единица урона за тик)")
    default boolean getCorpseLavaDamage() {
        return true;
    }

    @Comment("Максимальное кол-во урона который может получить труп, после чего исчезнет(типы урона для трупа определены отдельно)")
    default int getCorpseMaxHealth() {
        return 12000;
    }
    
    @Comment("Время существования трупа, после истечения которого труп пропадет и все вещи выпадут в мир, в тиках")
    default int getCorpseLifetime() {
        return 1200;
    }

    @Comment("Будет ли при возрождении игрока кастомные количество здоровья, еды и накладываться эффекты из списка ниже")
    default boolean getCustomRespawn() {
        return true;
    }

    @Comment("Уровень здоровья при спавне")
    default int getRespHealth() {
        return 6;
    }

    @Comment("Уровень голода при спавне")
    default int getRespFood() {
        return 6;
    }

    @Comment("Эффекты, которые будут выдаваться игроку при спавне")
    default List<PotionEffect> getRespEffects() {
        return List.of(
                new PotionEffect(PotionEffectType.DARKNESS, 100, 1, false, false, false),
                new PotionEffect(PotionEffectType.NAUSEA, 200, 1, false, false, false)
        );
    }

}
