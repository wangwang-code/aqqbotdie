package wangwng34.aqqbotdie;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public class DeathEventListener implements Listener {

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player deadPlayer = event.getEntity();
        String playerName = deadPlayer.getName();
        String deathMessage = event.getDeathMessage();

        // 获取死亡原因和具体击杀者信息
        EntityDamageEvent lastDamage = deadPlayer.getLastDamageCause();
        EntityDamageEvent.DamageCause deathCause = lastDamage != null ? lastDamage.getCause() : null;

        // 获取击杀者信息（可能是玩家或生物）
        String killerInfo = getKillerInfo(lastDamage);

        // 处理死亡消息
        if (deathMessage == null || deathMessage.isEmpty()) {
            deathMessage = playerName + " 死亡了";
        }

        // 调试输出
        if (Aqqbotdie.getInstance().isDebugMode()) {
            Aqqbotdie.getInstance().getLogger().info("========== 玩家死亡信息 ==========");
            Aqqbotdie.getInstance().getLogger().info("玩家名称: " + playerName);
            Aqqbotdie.getInstance().getLogger().info("死亡消息: " + deathMessage);
            Aqqbotdie.getInstance().getLogger().info("死亡原因: " + (deathCause != null ? deathCause.name() : "未知"));
            Aqqbotdie.getInstance().getLogger().info("击杀者信息: " + killerInfo);
            Aqqbotdie.getInstance().getLogger().info("================================");
        }

        // 构建发送消息
        String qqMessage = buildMessage(playerName, deathCause, killerInfo);

        // 发送到QQ群
        sendToQQGroup(qqMessage);
    }

    /**
     * 获取击杀者详细信息
     */
    private String getKillerInfo(EntityDamageEvent lastDamage) {
        if (lastDamage == null) return null;

        // 检查是否是实体攻击事件
        if (lastDamage instanceof EntityDamageByEntityEvent damageByEntityEvent) {
            Entity damager = damageByEntityEvent.getDamager();

            // 如果是玩家
            if (damager instanceof Player) {
                Player killer = (Player) damager;
                return "玩家 " + killer.getName();
            }

            // 如果是生物
            if (damager instanceof LivingEntity) {
                LivingEntity entity = (LivingEntity) damager;
                return getEntityChineseName(entity);
            }

            // 其他实体
            return getEntityTypeChineseName(damager.getType().name());
        }

        return null;
    }

    /**
     * 获取生物的中文名称
     */
    private String getEntityChineseName(LivingEntity entity) {
        String entityType = entity.getType().name();

        // 自定义名称（如果生物有自定义名称）
        if (entity.getCustomName() != null && !entity.getCustomName().isEmpty()) {
            return entity.getCustomName() + "(" + getEntityTypeChineseName(entityType) + ")";
        }

        return getEntityTypeChineseName(entityType);
    }

    /**
     * 实体类型转中文（完整版 - 基于1.21.1 EntityType）
     */
    private String getEntityTypeChineseName(String entityType) {
        return switch (entityType) {
            // 玩家
            case "PLAYER" -> "玩家";

            // 友好生物
            case "ALLAY" -> "悦灵";
            case "AXOLOTL" -> "美西螈";
            case "BAT" -> "蝙蝠";
            case "BEE" -> "蜜蜂";
            case "CAMEL" -> "骆驼";
            case "CAT" -> "猫";
            case "CHICKEN" -> "鸡";
            case "COD" -> "鳕鱼";
            case "COW" -> "牛";
            case "DOLPHIN" -> "海豚";
            case "DONKEY" -> "驴";
            case "FOX" -> "狐狸";
            case "FROG" -> "青蛙";
            case "GLOW_SQUID" -> "发光鱿鱼";
            case "GOAT" -> "山羊";
            case "HORSE" -> "马";
            case "IRON_GOLEM" -> "铁傀儡";
            case "LLAMA" -> "羊驼";
            case "MOOSHROOM" -> "哞菇";
            case "MULE" -> "骡";
            case "OCELOT" -> "豹猫";
            case "PANDA" -> "熊猫";
            case "PARROT" -> "鹦鹉";
            case "PIG" -> "猪";
            case "POLAR_BEAR" -> "北极熊";
            case "PUFFERFISH" -> "河豚";
            case "RABBIT" -> "兔子";
            case "SALMON" -> "鲑鱼";
            case "SHEEP" -> "羊";
            case "SKELETON_HORSE" -> "骷髅马";
            case "SNIFFER" -> "嗅探兽";
            case "SNOW_GOLEM" -> "雪傀儡";
            case "SQUID" -> "鱿鱼";
            case "STRIDER" -> "炽足兽";
            case "TADPOLE" -> "蝌蚪";
            case "TRADER_LLAMA" -> "行商羊驼";
            case "TROPICAL_FISH" -> "热带鱼";
            case "TURTLE" -> "海龟";
            case "VILLAGER" -> "村民";
            case "WANDERING_TRADER" -> "流浪商人";
            case "ZOMBIE_HORSE" -> "僵尸马";

            // 中立生物
            case "BOGGED" -> "沼骸";
            case "CAVE_SPIDER" -> "洞穴蜘蛛";
            case "CREAKING" -> "嘎枝";
            case "ENDERMAN" -> "末影人";
            case "HAPPY_GHAST" -> "愉悦恶魂";
            case "LLAMA_SPIT" -> "羊驼唾沫";
            case "PIGLIN" -> "猪灵";
            case "PIGLIN_BRUTE" -> "猪灵蛮兵";
            case "SPIDER" -> "蜘蛛";
            case "WOLF" -> "狼"; // 已驯服的狼会帮助主人
            case "ZOMBIFIED_PIGLIN" -> "僵尸猪灵";

            // 敌对生物
            case "ARMADILLO" -> "犰狳";
            case "BLAZE" -> "烈焰人";
            case "BREEZE" -> "旋风人";
            case "CREEPER" -> "苦力怕";
            case "DROWNED" -> "溺尸";
            case "ELDER_GUARDIAN" -> "远古守卫者";
            case "ENDER_DRAGON" -> "末影龙";
            case "ENDERMITE" -> "末影螨";
            case "EVOKER" -> "唤魔者";
            case "GHAST" -> "恶魂";
            case "GIANT" -> "巨人";
            case "GUARDIAN" -> "守卫者";
            case "HOGLIN" -> "疣猪兽";
            case "HUSK" -> "尸壳";
            case "ILLUSIONER" -> "幻术师";
            case "MAGMA_CUBE" -> "岩浆怪";
            case "NAUTILUS" -> "鹦鹉螺";
            case "PARCHED" -> "焦枯";
            case "PHANTOM" -> "幻翼";
            case "PILLAGER" -> "掠夺者";
            case "RAVAGER" -> "劫掠兽";
            case "SHULKER" -> "潜影贝";
            case "SILVERFISH" -> "蠹虫";
            case "SKELETON" -> "骷髅";
            case "SLIME" -> "史莱姆";
            case "STRAY" -> "流浪者";
            case "VEX" -> "恼鬼";
            case "VINDICATOR" -> "卫道士";
            case "WARDEN" -> "监守者";
            case "WITCH" -> "女巫";
            case "WITHER" -> "凋灵";
            case "WITHER_SKELETON" -> "凋灵骷髅";
            case "ZOGLIN" -> "僵尸疣猪兽";
            case "ZOMBIE" -> "僵尸";
            case "ZOMBIE_NAUTILUS" -> "僵尸鹦鹉螺";
            case "ZOMBIE_VILLAGER" -> "僵尸村民";

            // 效用型实体
            case "AREA_EFFECT_CLOUD" -> "效果区域云";
            case "ARMOR_STAND" -> "盔甲架";
            case "ARROW" -> "箭矢";
            case "BLOCK_DISPLAY" -> "方块展示实体";
            case "BREEZE_WIND_CHARGE" -> "旋风风弹";
            case "CHEST_MINECART" -> "运输矿车";
            case "COMMAND_BLOCK_MINECART" -> "命令方块矿车";
            case "COPPER_GOLEM" -> "铜傀儡";
            case "DRAGON_FIREBALL" -> "龙息火球";
            case "EGG" -> "鸡蛋";
            case "END_CRYSTAL" -> "末地水晶";
            case "ENDER_PEARL" -> "末影珍珠";
            case "EVOKER_FANGS" -> "唤魔者尖牙";
            case "EXPERIENCE_BOTTLE" -> "附魔之瓶";
            case "EXPERIENCE_ORB" -> "经验球";
            case "EYE_OF_ENDER" -> "末影之眼";
            case "FALLING_BLOCK" -> "下落的方块";
            case "FIREBALL" -> "火球";
            case "FIREWORK_ROCKET" -> "烟花火箭";
            case "FISHING_BOBBER" -> "浮漂";
            case "FURNACE_MINECART" -> "动力矿车";
            case "GLOW_ITEM_FRAME" -> "荧光物品展示框";
            case "HOPPER_MINECART" -> "漏斗矿车";
            case "INTERACTION" -> "交互实体";
            case "ITEM" -> "掉落物品";
            case "ITEM_DISPLAY" -> "物品展示实体";
            case "ITEM_FRAME" -> "物品展示框";
            case "LEASH_KNOT" -> "拴绳结";
            case "LIGHTNING_BOLT" -> "闪电";
            case "LINGERING_POTION" -> "滞留药水";
            case "MANNEQUIN" -> "人体模型";
            case "MARKER" -> "标记实体";
            case "MINECART" -> "矿车";
            case "OMINOUS_ITEM_SPAWNER" -> "不祥物品生成器";
            case "PAINTING" -> "画";
            case "SHULKER_BULLET" -> "潜影贝子弹";
            case "SMALL_FIREBALL" -> "小火球";
            case "SNOWBALL" -> "雪球";
            case "SPAWNER_MINECART" -> "刷怪笼矿车";
            case "SPECTRAL_ARROW" -> "光灵箭";
            case "SPLASH_POTION" -> "喷溅药水";
            case "TEXT_DISPLAY" -> "文本展示实体";
            case "TNT" -> "点燃的TNT";
            case "TNT_MINECART" -> "TNT矿车";
            case "TRIDENT" -> "三叉戟";
            case "WIND_CHARGE" -> "风弹";
            case "WITHER_SKULL" -> "凋灵之首";

            // 未知实体
            case "UNKNOWN" -> "未知实体";

            // 默认情况
            default -> entityType.toLowerCase().replace("_", " ");
        };
    }

    /**
     * 构建发送消息（简洁版）
     */
    private String buildMessage(String playerName,
                                EntityDamageEvent.DamageCause deathCause,
                                String killerInfo) {
        StringBuilder message = new StringBuilder();
        message.append("玩家 ").append(playerName).append(" 死亡");

        if (killerInfo != null) {
            message.append("，被 ").append(killerInfo).append(" 击杀");
        } else if (deathCause != null) {
            message.append("，死于 ").append(getChineseDeathCause(deathCause));
        }

        return message.toString();
    }

    /**
     * 将死亡原因转换为中文（完整版）
     */
    private String getChineseDeathCause(EntityDamageEvent.DamageCause cause) {
        return switch (cause) {
            // 基础伤害类型
            case KILL -> "被/kill命令处决";
            case WORLD_BORDER -> "世界边界";
            case CONTACT -> "接触伤害（仙人掌/滴水石/浆果丛）";
            case ENTITY_ATTACK -> "被攻击";
            case ENTITY_SWEEP_ATTACK -> "横扫攻击";
            case PROJECTILE -> "被投射物击中";
            case SUFFOCATION -> "窒息";
            case FALL -> "坠落";
            case FIRE -> "火焰";
            case FIRE_TICK -> "烧伤";
            case MELTING -> "融化";
            case LAVA -> "岩浆";
            case DROWNING -> "溺水";
            case BLOCK_EXPLOSION -> "方块爆炸";
            case ENTITY_EXPLOSION -> "实体爆炸";
            case VOID -> "虚空";
            case LIGHTNING -> "闪电";
            case SUICIDE -> "自杀";
            case STARVATION -> "饥饿";
            case POISON -> "中毒";
            case MAGIC -> "魔法";
            case WITHER -> "凋零";
            case FALLING_BLOCK -> "被下落的方块砸中";
            case THORNS -> "荆棘";
            case DRAGON_BREATH -> "龙息";
            case FLY_INTO_WALL -> "撞墙";
            case HOT_FLOOR -> "岩浆块";
            case CAMPFIRE -> "营火";
            case CRAMMING -> "实体挤压";
            case DRYOUT -> "脱水";
            case FREEZE -> "冻死";
            case SONIC_BOOM -> "监守者声波";
            case CUSTOM -> "自定义伤害";

            // 默认情况
            default -> cause.name().toLowerCase().replace("_", " ");
        };
    }

    /**
     * 发送消息到QQ群
     */
    private void sendToQQGroup(String message) {
        String qqGroup = Aqqbotdie.getInstance().getQqGroup();

        // 构建命令
        String command = "aqqbot send " + qqGroup + " " + message;

        // 通过控制台执行命令
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);

        // 调试输出
        if (Aqqbotdie.getInstance().isDebugMode()) {
            Aqqbotdie.getInstance().getLogger().info("发送到群 " + qqGroup + ": " + message);
            Aqqbotdie.getInstance().getLogger().info("执行命令: /" + command);
        }
    }
}