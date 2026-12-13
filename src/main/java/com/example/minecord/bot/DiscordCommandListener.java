package com.example.minecord.bot;

import com.example.minecord.MineCord;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.Command.Choice;
import java.util.List;
import java.util.ArrayList;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class DiscordCommandListener extends ListenerAdapter {

    private final MineCord plugin;
    public static final org.bukkit.Material[] BLOCK_MATERIALS = java.util.Arrays.stream(org.bukkit.Material.values())
            .filter(m -> m.isBlock() && !m.isLegacy())
            .toArray(org.bukkit.Material[]::new);
    public static final org.bukkit.Material[] PLACEABLE_BLOCK_MATERIALS = java.util.Arrays.stream(org.bukkit.Material.values())
            .filter(m -> m.isBlock() && m.isItem() && !m.isLegacy())
            .toArray(org.bukkit.Material[]::new);
    public static final org.bukkit.Material[] ITEM_MATERIALS = java.util.Arrays.stream(org.bukkit.Material.values())
            .filter(m -> m.isItem() && !m.isLegacy())
            .toArray(org.bukkit.Material[]::new);
    public static final org.bukkit.Statistic[] DIST_STATS = {
            org.bukkit.Statistic.WALK_ONE_CM, org.bukkit.Statistic.SPRINT_ONE_CM, org.bukkit.Statistic.SWIM_ONE_CM,
            org.bukkit.Statistic.FLY_ONE_CM, org.bukkit.Statistic.MINECART_ONE_CM, org.bukkit.Statistic.HORSE_ONE_CM,
            org.bukkit.Statistic.PIG_ONE_CM, org.bukkit.Statistic.BOAT_ONE_CM, org.bukkit.Statistic.AVIATE_ONE_CM,
            org.bukkit.Statistic.CLIMB_ONE_CM, org.bukkit.Statistic.FALL_ONE_CM, org.bukkit.Statistic.WALK_ON_WATER_ONE_CM,
            org.bukkit.Statistic.WALK_UNDER_WATER_ONE_CM, org.bukkit.Statistic.CROUCH_ONE_CM, org.bukkit.Statistic.STRIDER_ONE_CM,
            org.bukkit.Statistic.HAPPY_GHAST_ONE_CM, org.bukkit.Statistic.NAUTILUS_ONE_CM
    };
    private static final double ALLOCATED_CORES = detectAllocatedCpuCores();

    public DiscordCommandListener(MineCord plugin) {
        this.plugin = plugin;
        try {
            java.lang.management.OperatingSystemMXBean osBean = java.lang.management.ManagementFactory.getOperatingSystemMXBean();
            if (osBean instanceof com.sun.management.OperatingSystemMXBean sunOsBean) {
                sunOsBean.getProcessCpuLoad();
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public void onSlashCommandInteraction(@NotNull SlashCommandInteractionEvent event) {
        try {
            if (!plugin.isEnabled()) return;
            plugin.getLogger().info("[Discord] Користувач " + event.getUser().getName() + " використав команду: /" + event.getName());
            
            if (event.getName().equals("help")) {
                event.deferReply(true).queue();
                net.dv8tion.jda.api.EmbedBuilder embed = new net.dv8tion.jda.api.EmbedBuilder();
                embed.setTitle("📚 Доступні команди бота MineCord:");
                embed.setColor(0x5865F2); // Discord blurple

                String commands = "🔹 `/online` — Показує список гравців на сервері\n" +
                                  (plugin.isMapAvailable() ? "🔹 `/map` — Отримати посилання на веб-мапу сервера\n" : "") +
                                  "🔹 `/link [code]` — Прив'язати акаунт Minecraft до Discord (або інструкція)\n" +
                                  "🔹 `/help` — Показує це повідомлення\n" +
                                  "🔹 `/stats [гравець]` — Показати свою статистику або статистику гравця\n" +
                                  "🔹 `/serverinfo` — Інформація та стан сервера (TPS, CPU, RAM, онлайн)\n" +
                                  "🔹 `/top [категорія]` — Топ-10 гравців (абсолютний, час, відстань, вбивства, смерті, алмази, блоки)\n\n" +
                                  "👑 **Команди адміністратора:**\n" +
                                  "🔸 `/maintenance <увімкнути>` — Увімкнути/вимкнути режим технічних робіт\n" +
                                  "🔸 `/autorestart <add|remove|list|clear|toggle>` — Управління авторестартами сервера\n" +
                                  "🔸 `/queuerestart` — Одноразовий розумний рестарт при 0 онлайну\n" +
                                  "🔸 `/linkadmin <гравець> <користувач>` — Примусово прив'язати гравця до Discord\n" +
                                  "🔸 `/links` — Список усіх прив'язаних акаунтів (Minecraft ⮀ Discord)";
                embed.setDescription(commands);

                event.getHook().sendMessageEmbeds(embed.build()).queue();
            }
            else if (event.getName().equals("online")) {
                event.deferReply().queue();
                plugin.getServer().getScheduler().runTask(plugin, () -> {
                    int onlineCount = plugin.getServer().getOnlinePlayers().size();
                    int maxPlayers = plugin.getServer().getMaxPlayers();

                    net.dv8tion.jda.api.EmbedBuilder embed = new net.dv8tion.jda.api.EmbedBuilder();

                    if (onlineCount == 0) {
                        embed.setTitle(plugin.getLanguageManager().getRaw("discord.online-empty", onlineCount, maxPlayers));
                        embed.setColor(0xFF0000);
                    } else {
                        embed.setTitle(plugin.getLanguageManager().getRaw("discord.online-header", onlineCount, maxPlayers));
                        embed.setColor(0x00FF00);

                        StringBuilder playersList = new StringBuilder();
                        for (org.bukkit.entity.Player player : plugin.getServer().getOnlinePlayers()) {
                            playersList.append("`").append(player.getName()).append("` ");
                        }
                        embed.setDescription(playersList.toString());
                    }

                    event.getHook().sendMessageEmbeds(embed.build()).queue();
                });
            }
            else if (event.getName().equals("map")) {
                event.deferReply(true).queue();
                if (!plugin.isMapAvailable()) {
                    event.getHook().sendMessage("❌ На цьому сервері плагін веб-мапи не встановлений.").queue();
                    return;
                }
                String mapUrl = plugin.getConfig().getString("discord.map-url", "http://localhost:8100/");
                if (mapUrl == null || mapUrl.trim().isEmpty()) {
                    mapUrl = "http://localhost:8100/";
                }
                if (!mapUrl.endsWith("/")) mapUrl += "/";
                String fullUrl = mapUrl.contains("#") ? mapUrl : (mapUrl + "#world:0:0:0:1500:0:0:0:0:flat");
                event.getHook().sendMessage("🗺️ **Веб-мапа сервера (2D Flat):**\n[Натисніть тут, щоб відкрити мапу](" + fullUrl + ")").queue();
            }
            else if (event.getName().equals("link")) {
                event.deferReply(true).queue();
                net.dv8tion.jda.api.interactions.commands.OptionMapping codeOpt = event.getOption("code");
                if (codeOpt == null || codeOpt.getAsString().trim().isEmpty()) {
                    java.util.UUID existingUuid = plugin.getLinkManager().getUUIDFromDiscordId(event.getUser().getId());
                    if (existingUuid != null) {
                        String pName = plugin.getPlayerCacheManager() != null
                                ? plugin.getPlayerCacheManager().resolvePlayerName(existingUuid)
                                : null;
                        if (pName == null) {
                            org.bukkit.OfflinePlayer linkedPlayer = plugin.getServer().getOfflinePlayer(existingUuid);
                            pName = linkedPlayer.getName();
                        }
                        if (pName == null) pName = "Гравець";
                        event.getHook().sendMessage("✅ Ваш Discord акаунт вже прив'язано до Minecraft-акаунта **" + pName + "**!\n" +
                                "💡 Якщо ви бажаєте прив'язати інший акаунт, отримайте новий код у грі (`/discord link`) та введіть: `/link code: <новий_код>`")
                                .queue();
                        return;
                    }
                    event.getHook().sendMessageEmbeds(createLinkGuideEmbed("Щоб прив'язати свій Minecraft акаунт до Discord, виконайте прості дії:", false))
                            .queue();
                    return;
                }

                String code = codeOpt.getAsString().trim();
                java.util.UUID uuid = plugin.getLinkManager().getUUIDFromCode(code);

                if (uuid == null) {
                    event.getHook().sendMessageEmbeds(createLinkGuideEmbed("❌ **Невірний або застарілий код!**\nКод діє обмежений час (10 хвилин). Переконайтеся, що ви отримали актуальний код у грі через `/discord link` та ввели його без помилок.", false))
                            .queue();
                } else if (plugin.getLinkManager().isAdminLinked(uuid)) {
                    event.getHook().sendMessage("❌ Цей Minecraft-акаунт було прив'язано адміністратором (`/linkadmin`). Ви не можете самостійно змінити або перезаписати прив'язку. Зверніться до адміністратора сервера.")
                            .queue();
                } else {
                    plugin.getLinkManager().linkAccount(code, event.getUser().getId());
                    plugin.getServer().getScheduler().runTask(plugin, () -> {
                        // Get player name (even if offline)
                        org.bukkit.OfflinePlayer offlinePlayer = plugin.getServer().getOfflinePlayer(uuid);
                        String playerName = offlinePlayer.getName() != null ? offlinePlayer.getName() : "Гравця";

                        event.getHook().sendMessage("✅ Успіх! Ваш Discord акаунт успішно прив'язано до Minecraft-акаунта **" + playerName + "**.").queue();

                        // Notify player directly in-game if online and trigger role sync
                        Player onlinePlayer = plugin.getServer().getPlayer(uuid);
                        if (onlinePlayer != null) {
                            onlinePlayer.sendMessage(org.bukkit.ChatColor.GREEN + "✅ Ваш акаунт успішно прив'язано до Discord (" + event.getUser().getName() + ")!");
                            if (plugin.getRoleSyncManager() != null) {
                                plugin.getRoleSyncManager().syncPlayer(onlinePlayer);
                            }
                        }
                    });
                }
            }
            else if (event.getName().equals("maintenance")) {
                event.deferReply(true).queue();
                if (!isAdmin(event)) return;
                boolean enable = event.getOption("enabled").getAsBoolean();

                // Perform all server state changes on the main Minecraft thread
                plugin.getServer().getScheduler().runTask(plugin, () -> {
                    plugin.getConfig().set("maintenance.enabled", enable);
                    plugin.saveConfig();

                    if (enable) {
                        String kickMsg = plugin.getConfig().getString("maintenance.message", "🛠️ Сервер на тестуванні.");
                        kickMsg = org.bukkit.ChatColor.translateAlternateColorCodes('&', kickMsg);

                        int kickedCount = 0;
                        for (Player p : plugin.getServer().getOnlinePlayers()) {
                            // Kick players who are not OP and lack bypass permission
                            if (!p.isOp() && !p.hasPermission("minecord.maintenance.bypass")) {
                                p.kickPlayer(kickMsg);
                                kickedCount++;
                            }
                        }
                        event.getHook().sendMessage("🚧 Режим технічних робіт **УВІМКНЕНО**. Збережено в конфіг. Кікнуто звичайних гравців: " + kickedCount).queue();
                    } else {
                        event.getHook().sendMessage("✅ Режим технічних робіт **ВИМКНЕНО**. Збережено в конфіг. Сервер відкритий для всіх!").queue();
                    }
                });
            }
            else if (event.getName().equals("autorestart")) {
                event.deferReply(true).queue();
                if (!isAdmin(event)) return;
                String sub = event.getSubcommandName();
                if (sub == null) return;

                com.example.minecord.utils.AutoRestartManager manager = plugin.getAutoRestartManager();
                if (manager == null) {
                    event.getHook().sendMessage("❌ Менеджер авторестартів не ініціалізовано.").queue();
                    return;
                }

                plugin.getServer().getScheduler().runTask(plugin, () -> {
                    if (sub.equals("add")) {
                        String time = event.getOption("time").getAsString();
                        if (time.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
                            manager.addTime(time);
                            event.getHook().sendMessage("✅ Час `" + time + "` успішно додано до авторестартів.").queue();
                        } else {
                            event.getHook().sendMessage("❌ Невірний формат часу! Використовуйте HH:mm (наприклад, 04:00 або 15:30)").queue();
                        }
                    }
                    else if (sub.equals("remove")) {
                        String time = event.getOption("time").getAsString();
                        if (manager.removeTime(time)) {
                            event.getHook().sendMessage("✅ Час `" + time + "` видалено з розкладу.").queue();
                        } else {
                            event.getHook().sendMessage("❌ Такого часу немає в списку авторестартів.").queue();
                        }
                    }
                    else if (sub.equals("list")) {
                        java.util.List<String> times = manager.getTimes();
                        if (times.isEmpty()) {
                            event.getHook().sendMessage("ℹ️ Список авторестартів порожній.").queue();
                        } else {
                            net.dv8tion.jda.api.EmbedBuilder embed = new net.dv8tion.jda.api.EmbedBuilder();
                            embed.setTitle("⏰ Заплановані авторестарти");
                            embed.setColor(0x00FFFF);
                            StringBuilder sb = new StringBuilder();
                            for (String t : times) {
                                sb.append("• `").append(t).append("`\n");
                            }
                            embed.setDescription(sb.toString());
                            embed.setFooter("Час вказано за Києвом");

                            event.getHook().sendMessageEmbeds(embed.build()).queue();
                        }
                    }
                    else if (sub.equals("clear")) {
                        manager.clearTimes();
                        event.getHook().sendMessage("🗑️ Всі авторестарти повністю видалено.").queue();
                    }
                    else if (sub.equals("toggle")) {
                        boolean isPaused = !manager.isPaused();
                        manager.setPaused(isPaused);
                        if (isPaused) {
                            event.getHook().sendMessage("⏸️ **Авторестарти ПРИЗУПИНЕНО.** Сервер більше не буде автоматично перезавантажуватись.").queue();
                        } else {
                            event.getHook().sendMessage("▶️ **Авторестарти ВІДНОВЛЕНО.** Розклад знову працює.").queue();
                        }
                    }
                });
            }
            else if (event.getName().equals("queuerestart")) {
                event.deferReply(true).queue();
                if (!isAdmin(event)) return;
                if (plugin.getAutoRestartManager() == null) {
                    event.getHook().sendMessage("❌ Менеджер авторестартів не активний.").queue();
                    return;
                }
                plugin.getServer().getScheduler().runTask(plugin, () -> {
                    boolean isPending = plugin.getAutoRestartManager().toggleSmartRestart();
                    if (isPending) {
                        if (plugin.getServer().getOnlinePlayers().isEmpty()) {
                            event.getHook().sendMessage("✅ На сервері немає гравців. Одноразовий рестарт розпочнеться за кілька секунд!").queue();
                        } else {
                            event.getHook().sendMessage("⏳ **Одноразовий** розумний рестарт додано в чергу.\n" +
                                    "Він спрацює лише 1 раз, щойно онлайн опуститься до 0 гравців.\n" +
                                    "*(Повторний виклик команди скасує чергу)*").queue();
                        }
                    } else {
                        event.getHook().sendMessage("❌ Одноразовий рестарт із черги **СКАСОВАНО**.").queue();
                    }
                });
            }

            else if (event.getName().equals("serverinfo")) {
                event.deferReply().queue();
                plugin.getServer().getScheduler().runTask(plugin, () -> {
                    double tps = 20.0;
                    try {
                        tps = Math.min(20.0, plugin.getServer().getTPS()[0]);
                    } catch (Exception ignored) {}
                    final double currentTps = tps;
                    final int onlineCount = plugin.getServer().getOnlinePlayers().size();
                    final int maxPlayers = plugin.getServer().getMaxPlayers();
                    final String serverVersion = plugin.getServer().getVersion();

                    plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
                        Runtime runtime = Runtime.getRuntime();
                        long maxMemory = runtime.maxMemory();
                        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
                        double ramPercent = ((double) usedMemory / maxMemory) * 100.0;
                        String cpuInfo = getCpuUsageFormatted();

                        net.dv8tion.jda.api.EmbedBuilder embed = new net.dv8tion.jda.api.EmbedBuilder();
                        embed.setTitle("🖥️ Інформація та стан сервера");
                        embed.setColor(0x00FF00);

                        String tpsStatus = currentTps >= 18.5 ? "🟢 Стабільний" : (currentTps >= 15.0 ? "🟡 Невелике навантаження" : "🔴 Лаги");
                        embed.addField("📊 TPS", String.format("%.2f (%s)", currentTps, tpsStatus), true);
                        embed.addField("👥 Онлайн", onlineCount + " / " + maxPlayers, true);
                        embed.addField("💾 RAM (Використано)", String.format("%.1f%% (%.0f MB)", ramPercent, usedMemory / 1024.0 / 1024.0), true);
                        embed.addField("📦 RAM (Виділено)", String.format("%.0f MB", maxMemory / 1024.0 / 1024.0), true);
                        embed.addField("🧠 CPU (Навантаження)", cpuInfo, true);
                        embed.addField("⚙️ Ядро", serverVersion, false);

                        event.getHook().sendMessageEmbeds(embed.build()).queue();
                    });
                });
            }

        else if (event.getName().equals("stats")) {
            net.dv8tion.jda.api.interactions.commands.OptionMapping playerOpt = event.getOption("player");

            String inputPlayerName = null;
            java.util.List<java.util.UUID> candidateUuids = null;
            boolean isSelfStats = false;
            final String discordUserId = event.getUser().getId();

            if (playerOpt != null) {
                inputPlayerName = playerOpt.getAsString();
            } else {
                isSelfStats = true;
                candidateUuids = plugin.getLinkManager().getAllUUIDsFromDiscordId(discordUserId);
                if (candidateUuids.isEmpty()) {
                    event.deferReply(true).queue();
                    event.getHook().sendMessageEmbeds(createLinkGuideEmbed("Щоб переглядати **власну статистику** без введення нікнейма, прив'яжіть свій Minecraft акаунт до Discord."))
                            .queue();
                    return;
                }
            }

            event.deferReply().queue();

            final String targetName = inputPlayerName;
            final java.util.List<java.util.UUID> preferredUuids = candidateUuids;
            final boolean selfStats = isSelfStats;

            plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
                try {
                    org.bukkit.OfflinePlayer offlinePlayer = null;

                    if (plugin.getPlayerCacheManager() != null) {
                        offlinePlayer = plugin.getPlayerCacheManager().resolvePlayerWithData(targetName, preferredUuids);
                    }

                    if (offlinePlayer == null) {
                        if (preferredUuids != null && !preferredUuids.isEmpty()) {
                            offlinePlayer = plugin.getServer().getOfflinePlayer(preferredUuids.get(0));
                        } else if (targetName != null) {
                            offlinePlayer = plugin.getServer().getOfflinePlayer(targetName);
                        }
                    }

                    boolean isWhitelisted = (offlinePlayer != null && offlinePlayer.isWhitelisted()) ||
                            (targetName != null && plugin.getPlayerCacheManager() != null && plugin.getPlayerCacheManager().isWhitelisted(targetName));
                    boolean hasPlayed = offlinePlayer != null && (offlinePlayer.hasPlayedBefore() || offlinePlayer.isOnline() || offlinePlayer.getLastPlayed() > 0);
                    if (!hasPlayed && offlinePlayer != null && plugin.getPlayerCacheManager() != null) {
                        hasPlayed = plugin.getPlayerCacheManager().hasPlayerData(offlinePlayer);
                    }

                    if (offlinePlayer == null || (!hasPlayed && !isWhitelisted)) {
                        String nameToShow = targetName;
                        if (nameToShow == null && offlinePlayer != null) {
                            nameToShow = offlinePlayer.getName();
                            if (nameToShow == null && plugin.getPlayerCacheManager() != null) {
                                nameToShow = plugin.getPlayerCacheManager().resolvePlayerName(offlinePlayer.getUniqueId());
                            }
                        }
                        if (nameToShow == null && preferredUuids != null && !preferredUuids.isEmpty() && plugin.getPlayerCacheManager() != null) {
                            nameToShow = plugin.getPlayerCacheManager().resolvePlayerName(preferredUuids.get(0));
                        }
                        if (nameToShow == null) nameToShow = "невідомий";

                        event.getHook().sendMessage("❌ Гравця з ніком **" + nameToShow + "** не знайдено на сервері та у вайтлісті.").setEphemeral(true).queue();
                        return;
                    }

                    // Auto-heal links.yml if this was self-stats and the working UUID differs from the primary linked UUID
                    if (selfStats && offlinePlayer.getUniqueId() != null) {
                        java.util.UUID activeLinked = plugin.getLinkManager().getUUIDFromDiscordId(discordUserId);
                        if (activeLinked == null || !activeLinked.equals(offlinePlayer.getUniqueId())) {
                            plugin.getLinkManager().linkAccountDirectly(offlinePlayer.getUniqueId(), discordUserId);
                        }
                    }

                    net.dv8tion.jda.api.EmbedBuilder embed = new net.dv8tion.jda.api.EmbedBuilder();
                    String cachedName = (plugin.getPlayerCacheManager() != null && offlinePlayer != null) ? plugin.getPlayerCacheManager().resolvePlayerName(offlinePlayer.getUniqueId()) : null;
                    String displayName = (offlinePlayer != null && offlinePlayer.getName() != null) ? offlinePlayer.getName() : (cachedName != null ? cachedName : (targetName != null ? targetName : "Гравець"));
                    embed.setTitle("📊 Статистика гравця " + displayName);
                    embed.setThumbnail(com.example.minecord.utils.SkinHelper.getAvatarUrl(displayName));
                        
                    boolean isOnline = offlinePlayer.isOnline() && offlinePlayer.getPlayer() != null;
                    org.bukkit.entity.Player onlineP = isOnline ? offlinePlayer.getPlayer() : null;

                    int playerLevel = 0;
                    int playerTotalExp = 0;
                    if (isOnline) {
                        playerLevel = onlineP.getLevel();
                        playerTotalExp = onlineP.getTotalExperience();
                    } else if (plugin.getPlayerCacheManager() != null) {
                        com.example.minecord.utils.PlayerCacheManager.PlayerXpData xpData = plugin.getPlayerCacheManager().getPlayerXp(offlinePlayer);
                        playerLevel = xpData.level;
                        playerTotalExp = xpData.totalExp;
                    }

                    if (isOnline) {
                        embed.setColor(0x00FF00); // Green
                        embed.setDescription("🟢 **Статус:** Онлайн");
                        embed.addField("📶 Пінг", onlineP.getPing() + " ms", true);
                    } else {
                        embed.setColor(0x5865F2); // Blurple
                        if (!hasPlayed) {
                            embed.setDescription("⚪ **Статус:** У вайтлісті (ще не заходив на сервер)");
                            embed.addField("🕒 Останній вхід", "Ще не заходив", true);
                        } else {
                            embed.setDescription("🔴 **Статус:** Офлайн");
                            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm");
                            sdf.setTimeZone(java.util.TimeZone.getTimeZone("Europe/Kyiv"));
                            String lastSeen = offlinePlayer.getLastPlayed() > 0 ? sdf.format(new java.util.Date(offlinePlayer.getLastPlayed())) : "Невідомо";
                            embed.addField("🕒 Останній вхід", lastSeen, true);
                        }
                    }

                    int deaths = 0;
                    int mobKills = 0;
                    int playerKills = 0;
                    long playtimeTicks = 0;

                    if (isOnline) {
                        try { deaths = onlineP.getStatistic(org.bukkit.Statistic.DEATHS); } catch (Exception ignored) {}
                        try { mobKills = onlineP.getStatistic(org.bukkit.Statistic.MOB_KILLS); } catch (Exception ignored) {}
                        try { playerKills = onlineP.getStatistic(org.bukkit.Statistic.PLAYER_KILLS); } catch (Exception ignored) {}
                        try { playtimeTicks = onlineP.getStatistic(org.bukkit.Statistic.PLAY_ONE_MINUTE); } catch (Exception ignored) {}
                    } else {
                        try { deaths = offlinePlayer.getStatistic(org.bukkit.Statistic.DEATHS); } catch (Exception ignored) {}
                        try { mobKills = offlinePlayer.getStatistic(org.bukkit.Statistic.MOB_KILLS); } catch (Exception ignored) {}
                        try { playerKills = offlinePlayer.getStatistic(org.bukkit.Statistic.PLAYER_KILLS); } catch (Exception ignored) {}
                        try { playtimeTicks = offlinePlayer.getStatistic(org.bukkit.Statistic.PLAY_ONE_MINUTE); } catch (Exception ignored) {}
                    }

                    long playtimeHours = playtimeTicks / (20 * 60 * 60);
                    long playtimeMins = (playtimeTicks / (20 * 60)) % 60;

                    int completedAdv = 0;
                    int totalAdv = 110;
                    if (plugin.getPlayerCacheManager() != null) {
                        completedAdv = plugin.getPlayerCacheManager().getPlayerAdvancements(offlinePlayer);
                        totalAdv = plugin.getPlayerCacheManager().getTotalAdvancements();
                    }

                    int blocksBroken = 0;
                    int blocksPlaced = 0;
                    int itemsPickedUp = 0;

                    if (isOnline) {
                        for (org.bukkit.Material mat : BLOCK_MATERIALS) {
                            try { blocksBroken += onlineP.getStatistic(org.bukkit.Statistic.MINE_BLOCK, mat); } catch (Exception ignored) {}
                        }
                        for (org.bukkit.Material mat : PLACEABLE_BLOCK_MATERIALS) {
                            try { blocksPlaced += onlineP.getStatistic(org.bukkit.Statistic.USE_ITEM, mat); } catch (Exception ignored) {}
                        }
                        for (org.bukkit.Material mat : ITEM_MATERIALS) {
                            try { itemsPickedUp += onlineP.getStatistic(org.bukkit.Statistic.PICKUP, mat); } catch (Exception ignored) {}
                        }
                    } else {
                        for (org.bukkit.Material mat : BLOCK_MATERIALS) {
                            try { blocksBroken += offlinePlayer.getStatistic(org.bukkit.Statistic.MINE_BLOCK, mat); } catch (Exception ignored) {}
                        }
                        for (org.bukkit.Material mat : PLACEABLE_BLOCK_MATERIALS) {
                            try { blocksPlaced += offlinePlayer.getStatistic(org.bukkit.Statistic.USE_ITEM, mat); } catch (Exception ignored) {}
                        }
                        for (org.bukkit.Material mat : ITEM_MATERIALS) {
                            try { itemsPickedUp += offlinePlayer.getStatistic(org.bukkit.Statistic.PICKUP, mat); } catch (Exception ignored) {}
                        }
                    }

                    long distanceCm = 0;
                    if (isOnline) {
                        for (org.bukkit.Statistic s : DIST_STATS) {
                            try { distanceCm += onlineP.getStatistic(s); } catch (Exception ignored) {}
                        }
                    } else {
                        for (org.bukkit.Statistic s : DIST_STATS) {
                            try { distanceCm += offlinePlayer.getStatistic(s); } catch (Exception ignored) {}
                        }
                    }
                    long distanceBlocks = distanceCm / 100;
                    long distanceKm = distanceBlocks / 1000;

                    String levelDisplay = playerLevel + " lvl";
                    if (playerTotalExp > 0) {
                        levelDisplay += " (" + String.format(java.util.Locale.US, "%,d", playerTotalExp) + " XP)";
                    }
                    embed.addField("🌟 Рівень", levelDisplay, true);
                    embed.addField("🏆 Досягнення", completedAdv + " / " + totalAdv, true);
                    embed.addField("☠️ Смертей", String.valueOf(deaths), true);
                    embed.addField("⚔️ Вбивств (Мобів/Гравців)", mobKills + " / " + playerKills, true);
                    embed.addField("⏱️ Награний час", playtimeHours + " год. " + playtimeMins + " хв.", true);
                    embed.addField("⛏️ Зламано блоків", String.valueOf(blocksBroken), true);
                    embed.addField("🧱 Поставлено блоків", String.valueOf(blocksPlaced), true);
                    embed.addField("🎒 Підібрано предметів", String.valueOf(itemsPickedUp), true);
                    embed.addField("🏃 Подолано відстані", distanceKm + " км (" + distanceBlocks + " блоків)", false);

                    if (!isOnline && offlinePlayer.getFirstPlayed() > 0) {
                        java.text.SimpleDateFormat sdfDate = new java.text.SimpleDateFormat("dd.MM.yyyy");
                        sdfDate.setTimeZone(java.util.TimeZone.getTimeZone("Europe/Kyiv"));
                        embed.setFooter("MineCord • Перший вхід: " + sdfDate.format(new java.util.Date(offlinePlayer.getFirstPlayed())));
                    }

                    event.getHook().sendMessageEmbeds(embed.build()).queue();
                } catch (Throwable t) {
                    plugin.getLogger().log(java.util.logging.Level.SEVERE, "[MineCord] Помилка обробки /stats: " + t.getMessage(), t);
                    event.getHook().sendMessage("❌ Не вдалося отримати статистику гравця. Перевірте консоль.").setEphemeral(true).queue();
                }
            });
        }
        else if (event.getName().equals("linkadmin")) {
            event.deferReply(true).queue();
            if (!isAdmin(event)) return;
            String playerName = event.getOption("player").getAsString();
            net.dv8tion.jda.api.entities.User discordUser = event.getOption("user").getAsUser();

            if (discordUser.isBot() || discordUser.isSystem()) {
                event.getHook().sendMessage("❌ Не можна прив'язувати Minecraft-акаунт до бота! Будь ласка, оберіть реального користувача Discord.").setEphemeral(true).queue();
                return;
            }
            
            plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
                try {
                    org.bukkit.OfflinePlayer offlinePlayer = plugin.getPlayerCacheManager() != null 
                            ? plugin.getPlayerCacheManager().resolvePlayerWithData(playerName, (java.util.List<java.util.UUID>) null) 
                            : plugin.getServer().getOfflinePlayer(playerName);
                    boolean isWhitelisted = (offlinePlayer != null && offlinePlayer.isWhitelisted()) ||
                            (plugin.getPlayerCacheManager() != null && plugin.getPlayerCacheManager().isWhitelisted(playerName));
                    boolean hasPlayed = offlinePlayer != null && (offlinePlayer.hasPlayedBefore() || offlinePlayer.isOnline() || offlinePlayer.getLastPlayed() > 0);
                    if (!hasPlayed && offlinePlayer != null && plugin.getPlayerCacheManager() != null) {
                        hasPlayed = plugin.getPlayerCacheManager().hasPlayerData(offlinePlayer);
                    }
                    if (offlinePlayer == null || (!hasPlayed && !isWhitelisted)) {
                        event.getHook().sendMessage("❌ Гравця **" + playerName + "** не знайдено на сервері та у вайтлісті.").setEphemeral(true).queue();
                        return;
                    }

                    String cachedName = plugin.getPlayerCacheManager() != null ? plugin.getPlayerCacheManager().resolvePlayerName(offlinePlayer.getUniqueId()) : null;
                    String name = (offlinePlayer != null && offlinePlayer.getName() != null) ? offlinePlayer.getName() : (cachedName != null ? cachedName : playerName);

                    java.util.UUID targetUuid = offlinePlayer.getUniqueId();
                    String currentDiscordId = plugin.getLinkManager().getDiscordId(targetUuid);
                    if (currentDiscordId != null && currentDiscordId.equals(discordUser.getId())) {
                        event.getHook().sendMessage("ℹ️ Акаунт Minecraft **" + name + "** вже прив'язаний до користувача Discord " + discordUser.getAsMention() + "!").queue();
                        return;
                    }

                    boolean wasReLinked = currentDiscordId != null;
                    plugin.getLinkManager().linkAccountDirectly(targetUuid, discordUser.getId());

                    if (wasReLinked) {
                        event.getHook().sendMessage("🔄 Акаунт Minecraft **" + name + "** переприв'язано на нового користувача Discord " + discordUser.getAsMention() + "!").queue();
                    } else {
                        event.getHook().sendMessage("✅ Акаунт Minecraft **" + name + "** успішно прив'язано до Discord " + discordUser.getAsMention() + "!").queue();
                    }

                    if (plugin.isEnabled() && plugin.getRoleSyncManager() != null) {
                        plugin.getServer().getScheduler().runTask(plugin, () -> {
                            Player onlineP = plugin.getServer().getPlayer(targetUuid);
                            if (onlineP != null && onlineP.isOnline()) {
                                plugin.getRoleSyncManager().syncPlayer(onlineP);
                                onlineP.sendMessage(org.bukkit.ChatColor.GREEN + "✅ Ваш акаунт прив'язано до Discord адміністратором! Ролі синхронізовано.");
                            }
                        });
                    }
                } catch (Throwable t) {
                    plugin.getLogger().log(java.util.logging.Level.SEVERE, "[MineCord] Помилка linkadmin: " + t.getMessage(), t);
                    event.getHook().sendMessage("❌ Помилка прив'язки акаунта.").setEphemeral(true).queue();
                }
            });
        }
        else if (event.getName().equals("links")) {
            event.deferReply(true).queue();
            if (!isAdmin(event)) return;

            plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
                try {
                    java.util.Map<java.util.UUID, String> allLinks = plugin.getLinkManager().getAllLinks();
                    net.dv8tion.jda.api.EmbedBuilder embed = new net.dv8tion.jda.api.EmbedBuilder();
                    embed.setTitle("🔗 Список прив'язаних акаунтів (" + allLinks.size() + ")");
                    embed.setColor(0x5865F2);

                    if (allLinks.isEmpty()) {
                        embed.setDescription("*Прив'язаних акаунтів поки немає.*");
                    } else {
                        StringBuilder sb = new StringBuilder();
                        int count = 0;
                        for (java.util.Map.Entry<java.util.UUID, String> entry : allLinks.entrySet()) {
                            java.util.UUID uuid = entry.getKey();
                            String discordId = entry.getValue();
                            String pName = plugin.getPlayerCacheManager() != null ? plugin.getPlayerCacheManager().resolvePlayerName(uuid) : null;
                            if (pName == null) {
                                org.bukkit.OfflinePlayer op = plugin.getServer().getOfflinePlayer(uuid);
                                pName = op.getName() != null ? op.getName() : uuid.toString().substring(0, 8);
                            }
                            boolean adminLinked = plugin.getLinkManager().isAdminLinked(uuid);
                            String line = "• **" + pName + "** ⮀ <@" + discordId + ">" + (adminLinked ? " `👑 linkadmin`" : "") + "\n";

                            if (sb.length() + line.length() > 3800) {
                                sb.append("\n*...і ще ").append(allLinks.size() - count).append(" акаунтів.*");
                                break;
                            }
                            sb.append(line);
                            count++;
                        }
                        embed.setDescription(sb.toString());
                    }
                    embed.setFooter("MineCord • Прив'язки акаунтів");
                    event.getHook().sendMessageEmbeds(embed.build()).queue();
                } catch (Throwable t) {
                    plugin.getLogger().log(java.util.logging.Level.SEVERE, "[MineCord] Помилка /links: " + t.getMessage(), t);
                    event.getHook().sendMessage("❌ Не вдалося отримати список прив'язаних акаунтів.").setEphemeral(true).queue();
                }
            });
        }
        else if (event.getName().equals("top")) {
            event.deferReply().queue();
            String category = event.getOption("category") != null ? event.getOption("category").getAsString() : "overall";
            String normCat = plugin.getLeaderboardManager().normalizeCategory(category);
            String catTitle = plugin.getLeaderboardManager().getCategoryTitle(normCat);

            plugin.getLeaderboardManager().getTopAsync(normCat, 10, entries -> {
                net.dv8tion.jda.api.EmbedBuilder embed = new net.dv8tion.jda.api.EmbedBuilder();
                embed.setTitle("🏆 Топ-10: " + catTitle);
                embed.setColor(0xFFD700);

                if (entries == null || entries.isEmpty()) {
                    embed.setDescription("*Дані для цього рейтингу поки що відсутні.*");
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < entries.size(); i++) {
                        com.example.minecord.utils.LeaderboardManager.TopEntry entry = entries.get(i);
                        String medal = switch (i) {
                            case 0 -> "🥇";
                            case 1 -> "🥈";
                            case 2 -> "🥉";
                            default -> "`" + (i + 1) + ".`";
                        };
                        sb.append(medal).append(" **").append(entry.getName()).append("** — `").append(entry.getFormattedValue()).append("`\n");
                    }
                    embed.setDescription(sb.toString());

                    // Top 1 avatar thumbnail
                    String top1 = entries.get(0).getName();
                    embed.setThumbnail(com.example.minecord.utils.SkinHelper.getAvatarUrl(top1));
                }

                embed.setFooter("MineCord Leaderboards • Оновлюється кожні 3 хвилини");
                event.getHook().sendMessageEmbeds(embed.build()).queue();
            });
        }
        else {
            event.deferReply(true).queue();
            event.getHook().sendMessage("❌ Невідома команда: /" + event.getName()).queue();
        }
        } catch (Throwable e) {
            plugin.getLogger().log(java.util.logging.Level.SEVERE, "[MineCord] Сталася непередбачувана помилка при виконанні команди /" + event.getName(), e);
            try {
                if (event.isAcknowledged()) {
                    event.getHook().sendMessage("❌ Внутрішня помилка бота при виконанні команди. Перевірте консоль.").setEphemeral(true).queue(null, err -> {});
                } else {
                    event.reply("❌ Внутрішня помилка бота при виконанні команди. Перевірте консоль.").setEphemeral(true).queue(null, err -> {});
                }
            } catch (Throwable ignored) {}
        }
    }

    @Override
    public void onButtonInteraction(@NotNull net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent event) {
        try {
            if (event.getComponentId().startsWith("report_done_")) {
                if (event.getMember() == null || !(event.getMember().hasPermission(Permission.ADMINISTRATOR)
                        || event.getMember().hasPermission(Permission.MODERATE_MEMBERS)
                        || event.getMember().hasPermission(Permission.MESSAGE_MANAGE))) {
                    event.reply("❌ Тільки модератори можуть позначати скарги як оброблені.").setEphemeral(true).queue();
                    return;
                }
                if (event.getMessage().getEmbeds().isEmpty()) return;

                net.dv8tion.jda.api.EmbedBuilder eb = new net.dv8tion.jda.api.EmbedBuilder(event.getMessage().getEmbeds().get(0));
                eb.setColor(0x00FF00);
                eb.addField("Статус", "✅ Оброблено модератором " + event.getUser().getAsMention(), false);

                event.editMessageEmbeds(eb.build()).setComponents().queue();
            }
        } catch (Throwable t) {
            plugin.getLogger().log(java.util.logging.Level.SEVERE, "[MineCord] Помилка обробки кнопки: " + t.getMessage(), t);
        }
    }

    @Override
    public void onCommandAutoCompleteInteraction(@NotNull CommandAutoCompleteInteractionEvent event) {
        try {
            if (event.getName().equals("stats") || event.getName().equals("linkadmin")) {
                if (event.getFocusedOption().getName().equals("player")) {
                    String partialName = event.getFocusedOption().getValue();
                    List<String> matches;
                    if (plugin.getPlayerCacheManager() != null) {
                        if (event.getName().equals("linkadmin")) {
                            matches = plugin.getPlayerCacheManager().getMatchingWhitelistedPlayers(partialName);
                        } else {
                            matches = plugin.getPlayerCacheManager().getMatchingPlayers(partialName);
                        }
                    } else {
                        matches = new ArrayList<>();
                        for (Player p : plugin.getServer().getOnlinePlayers()) {
                            String name = p.getName();
                            if (com.example.minecord.utils.PlayerCacheManager.isValidMinecraftUsername(name) && name.toLowerCase().startsWith(partialName.toLowerCase())) {
                                matches.add(name);
                                if (matches.size() >= 25) break;
                            }
                        }
                    }

                    List<Choice> choices = new ArrayList<>();
                    for (String name : matches) {
                        choices.add(new Choice(name, name));
                    }
                    event.replyChoices(choices).queue();
                    return;
                }
            }
        } catch (Throwable t) {
            plugin.getLogger().log(java.util.logging.Level.WARNING, "[MineCord] Помилка автодоповнення: " + t.getMessage(), t);
        }

        try {
            event.replyChoices(java.util.Collections.emptyList()).queue();
        } catch (Throwable ignored) {}
    }

    private boolean isAdmin(SlashCommandInteractionEvent event) {
        if (event.getMember() != null && event.getMember().hasPermission(net.dv8tion.jda.api.Permission.ADMINISTRATOR)) {
            return true;
        }
        if (event.isAcknowledged()) {
            event.getHook().sendMessage("❌ Ця команда доступна лише адміністраторам сервера.").setEphemeral(true).queue();
        } else {
            event.reply("❌ Ця команда доступна лише адміністраторам сервера.").setEphemeral(true).queue();
        }
        return false;
    }

    public static net.dv8tion.jda.api.entities.MessageEmbed createLinkGuideEmbed(String description) {
        return createLinkGuideEmbed(description, true);
    }

    public static net.dv8tion.jda.api.entities.MessageEmbed createLinkGuideEmbed(String description, boolean includeStatsHint) {
        net.dv8tion.jda.api.EmbedBuilder embed = new net.dv8tion.jda.api.EmbedBuilder();
        embed.setTitle("🔗 Прив'яжіть свій акаунт Minecraft");
        embed.setColor(0x5865F2);
        if (description != null && !description.isEmpty()) {
            embed.setDescription(description + "\n");
        } else {
            embed.setDescription("Щоб виконати цю дію, необхідно прив'язати свій Minecraft акаунт до Discord.\n");
        }
        embed.addField("🎮 Спосіб 1: Самостійно через гру",
                "1. Зайдіть на сервер у Minecraft та введіть: `/discord link`\n" +
                "2. Отримайте 4-значний код\n" +
                "3. Введіть тут команду: `/link code: <ваш_код>`", false);
        embed.addField("👑 Спосіб 2: Через адміністратора",
                "Зверніться до адміністратора, щоб він прив'язав ваш акаунт командою `/linkadmin`.", false);
        if (includeStatsHint) {
            embed.addField("💡 Статистика іншого гравця",
                    "Ви також можете переглянути статистику будь-якого гравця за ніком:\n`/stats player: <нікнейм>`\n\n*Для інформації про стан сервера використовуйте:* `/serverinfo`", false);
            embed.setFooter("MineCord • Статистика гравців");
        } else {
            embed.setFooter("MineCord • Прив'язка акаунта");
        }
        return embed.build();
    }

    private String getCpuUsageFormatted() {
        double allocatedCores = ALLOCATED_CORES;
        int jvmProcs = Math.max(1, Runtime.getRuntime().availableProcessors());

        double load = -1.0;
        try {
            java.lang.management.OperatingSystemMXBean osBean = java.lang.management.ManagementFactory.getOperatingSystemMXBean();
            if (osBean instanceof com.sun.management.OperatingSystemMXBean sunOsBean) {
                load = sunOsBean.getProcessCpuLoad();
                if (load < 0.0 || Double.isNaN(load)) {
                    load = sunOsBean.getCpuLoad();
                }
            }
        } catch (Throwable ignored) {}

        if (load < 0.0 || Double.isNaN(load)) {
            load = 0.0;
        }

        double usedCores = Math.max(0.0, load * jvmProcs);
        if (usedCores > allocatedCores) {
            usedCores = allocatedCores;
        }
        double cpuPercent = allocatedCores > 0.0 ? Math.min(100.0, (usedCores / allocatedCores) * 100.0) : 0.0;

        String totalCoresStr = Math.abs(allocatedCores - Math.round(allocatedCores)) < 0.05
                ? String.valueOf(Math.round(allocatedCores))
                : String.format(java.util.Locale.US, "%.1f", allocatedCores);
        String coresUnit = formatCoresUnit(allocatedCores);

        return String.format(java.util.Locale.US, "%.1f%% (%.2f / %s %s)", cpuPercent, usedCores, totalCoresStr, coresUnit);
    }

    private static double detectAllocatedCpuCores() {
        // 1. Check cgroup v2 (/sys/fs/cgroup/cpu.max -> "<quota> <period>")
        try {
            java.nio.file.Path cpuMaxPath = java.nio.file.Paths.get("/sys/fs/cgroup/cpu.max");
            if (java.nio.file.Files.isReadable(cpuMaxPath)) {
                String content = java.nio.file.Files.readString(cpuMaxPath).trim();
                String[] parts = content.split("\\s+");
                if (parts.length >= 2 && !"max".equalsIgnoreCase(parts[0])) {
                    long quota = Long.parseLong(parts[0]);
                    long period = Long.parseLong(parts[1]);
                    if (quota > 0 && period > 0) {
                        return (double) quota / period;
                    }
                }
            }
        } catch (Throwable ignored) {}

        // 2. Check cgroup v1 (/sys/fs/cgroup/cpu/cpu.cfs_quota_us & cpu.cfs_period_us)
        try {
            java.nio.file.Path quotaPath = java.nio.file.Paths.get("/sys/fs/cgroup/cpu/cpu.cfs_quota_us");
            java.nio.file.Path periodPath = java.nio.file.Paths.get("/sys/fs/cgroup/cpu/cpu.cfs_period_us");
            if (java.nio.file.Files.isReadable(quotaPath) && java.nio.file.Files.isReadable(periodPath)) {
                long quota = Long.parseLong(java.nio.file.Files.readString(quotaPath).trim());
                long period = Long.parseLong(java.nio.file.Files.readString(periodPath).trim());
                if (quota > 0 && period > 0) {
                    return (double) quota / period;
                }
            }
        } catch (Throwable ignored) {}

        return Math.max(1, Runtime.getRuntime().availableProcessors());
    }

    private String formatCoresUnit(double cores) {
        if (Math.abs(cores - Math.round(cores)) >= 0.05) {
            return "ядра";
        }
        long n = Math.abs(Math.round(cores));
        long mod100 = n % 100;
        long mod10 = n % 10;
        if (mod100 >= 11 && mod100 <= 14) {
            return "ядер";
        }
        if (mod10 == 1) {
            return "ядро";
        }
        if (mod10 >= 2 && mod10 <= 4) {
            return "ядра";
        }
        return "ядер";
    }
}
