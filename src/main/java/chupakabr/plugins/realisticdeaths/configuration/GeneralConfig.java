package chupakabr.plugins.realisticdeaths.configuration;

import chupakabr.plugins.util.configuration.ConfigName;
import de.exlll.configlib.Comment;
import de.exlll.configlib.Configuration;
import lombok.Getter;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

@Getter
@ConfigName
@Configuration
@SuppressWarnings("FieldMayBeFinal")
public class GeneralConfig {

    @Comment("Будет ли труп получать урон в лаве(1 единица урона за тик)")
    private boolean corpseLavaDamage = true;

    @Comment("Максимальное кол-во урона который может получить труп, после чего исчезнет(типы урона для трупа определены отдельно)")
    private int corpseMaxHealth = 12000;

    @Comment("Время существования трупа, после истечения которого труп пропадет и все вещи выпадут в мир, в тиках")
    private int corpseLifetime = 1200;

    @Comment("Будет ли при возрождении игрока кастомные количество здоровья, еды и накладываться эффекты из списка ниже")
    private boolean customRespawn = true;

    @Comment("Уровень здоровья при спавне")
    private int respHealth = 6;

    @Comment("Уровень голода при спавне")
    private int respFood = 6;

    @Comment("Эффекты, которые будут выдаваться игроку при спавне")
    private List<PotionEffect> respEffects = List.of(
            new PotionEffect(PotionEffectType.DARKNESS, 100, 1, false, false, false),
            new PotionEffect(PotionEffectType.NAUSEA, 200, 1, false, false, false)
    );

}

//@ConfigName("config")
